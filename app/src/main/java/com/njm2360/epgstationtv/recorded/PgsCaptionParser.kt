package com.njm2360.epgstationtv.recorded

import android.graphics.Bitmap
import android.graphics.Color
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.text.Cue
import androidx.media3.common.util.Consumer
import androidx.media3.common.util.ParsableByteArray
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.extractor.text.CuesWithTiming
import androidx.media3.extractor.text.SubtitleParser
import java.io.ByteArrayOutputStream
import java.util.zip.Inflater

/**
 * 画像の字幕（PGS）を読む。rigaya版Amatsukazeで作ったMKVでは、2行の字幕が行ごとの画像に分かれる。
 * Media3のPgsParserは画像が1枚の場合しか読めず、白も灰色になるので使わない
 */
@OptIn(UnstableApi::class)
class PgsCaptionParser : SubtitleParser {
    private val input = ParsableByteArray()
    private val inflated = ParsableByteArray()
    private val inflater = Inflater()

    override fun getCueReplacementBehavior() = Format.CUE_REPLACEMENT_BEHAVIOR_REPLACE

    override fun parse(data: ByteArray, offset: Int, length: Int, outputOptions: SubtitleParser.OutputOptions, output: Consumer<CuesWithTiming>) {
        input.reset(data, offset + length)
        input.position = offset
        // MKVの中ではzlibで圧縮されていることがあり、Media3は圧縮されたまま渡す
        val pgs = if (Util.maybeInflate(input, inflated, inflater)) inflated.apply { position = 0 } else input
        output.accept(CuesWithTiming(PgsDisplaySet().read(pgs), C.TIME_UNSET, C.TIME_UNSET))
    }
}

/** 1回に表示する字幕。画像が無い場合は、前の字幕を消す */
@OptIn(UnstableApi::class)
private class PgsDisplaySet {
    private class Image(val width: Int, val height: Int, val size: Int) {
        val data = ByteArrayOutputStream(size)
    }

    private class Placement(val imageId: Int, val x: Int, val y: Int)

    private var planeWidth = 0
    private var planeHeight = 0
    private val palette = IntArray(256)
    private val images = mutableMapOf<Int, Image>()
    private val placements = mutableListOf<Placement>()

    fun read(pgs: ParsableByteArray): List<Cue> {
        while (pgs.bytesLeft() >= 3) {
            val type = pgs.readUnsignedByte()
            val end = pgs.readUnsignedShort() + pgs.position
            if (end > pgs.limit()) break
            when (type) {
                0x14 -> readPalette(pgs, end)
                0x15 -> readImage(pgs, end)
                0x16 -> readPlacements(pgs, end)
            }
            pgs.position = end
        }
        return placements.mapNotNull(::toCue)
    }

    /** 色はBT.709のYCrCbで、輝度の範囲は16〜235 */
    private fun readPalette(pgs: ParsableByteArray, end: Int) {
        pgs.skipBytes(2)
        while (end - pgs.position >= 5) {
            val index = pgs.readUnsignedByte()
            val y = 1.1644f * (pgs.readUnsignedByte() - 16)
            val cr = pgs.readUnsignedByte() - 128
            val cb = pgs.readUnsignedByte() - 128
            val alpha = pgs.readUnsignedByte()
            palette[index] = Color.argb(alpha, level(y + 1.7927f * cr), level(y - 0.2132f * cb - 0.5329f * cr), level(y + 2.1124f * cb))
        }
    }

    private fun level(value: Float) = Math.round(value).coerceIn(0, 255)

    /** 大きい画像は複数に分かれて届く。大きさは最初の1つだけに入る */
    private fun readImage(pgs: ParsableByteArray, end: Int) {
        if (end - pgs.position < 4) return
        val id = pgs.readUnsignedShort()
        pgs.skipBytes(1)
        val isFirst = pgs.readUnsignedByte() and 0x80 != 0
        if (isFirst) {
            if (end - pgs.position < 7) return
            val size = pgs.readUnsignedInt24() - 4
            images[id] = Image(width = pgs.readUnsignedShort(), height = pgs.readUnsignedShort(), size = size.coerceAtLeast(0))
        }
        images[id]?.data?.write(pgs.data, pgs.position, end - pgs.position)
    }

    private fun readPlacements(pgs: ParsableByteArray, end: Int) {
        if (end - pgs.position < 11) return
        planeWidth = pgs.readUnsignedShort()
        planeHeight = pgs.readUnsignedShort()
        pgs.skipBytes(7)
        while (end - pgs.position >= 8) {
            val id = pgs.readUnsignedShort()
            pgs.skipBytes(1)
            val isCropped = pgs.readUnsignedByte() and 0x80 != 0
            placements += Placement(id, x = pgs.readUnsignedShort(), y = pgs.readUnsignedShort())
            if (isCropped) pgs.skipBytes(minOf(8, end - pgs.position))
        }
    }

    private fun toCue(placement: Placement): Cue? {
        val image = images[placement.imageId] ?: return null
        if (planeWidth == 0 || planeHeight == 0 || image.width == 0 || image.height == 0 || image.data.size() != image.size) return null
        return Cue.Builder()
            .setBitmap(Bitmap.createBitmap(decode(image), image.width, image.height, Bitmap.Config.ARGB_8888))
            .setPosition(placement.x.toFloat() / planeWidth)
            .setPositionAnchor(Cue.ANCHOR_TYPE_START)
            .setLine(placement.y.toFloat() / planeHeight, Cue.LINE_TYPE_FRACTION)
            .setLineAnchor(Cue.ANCHOR_TYPE_START)
            .setSize(image.width.toFloat() / planeWidth)
            .setBitmapHeight(image.height.toFloat() / planeHeight)
            .build()
    }

    /** 0以外は1画素の色。0の後には、同じ色が続く長さと色が入る。長さが0の場合は行の終わり */
    private fun decode(image: Image): IntArray {
        val pixels = IntArray(image.width * image.height)
        val runs = ParsableByteArray(image.data.toByteArray())
        var i = 0
        while (i < pixels.size && runs.bytesLeft() > 0) {
            val color = runs.readUnsignedByte()
            if (color != 0) {
                pixels[i++] = palette[color]
                continue
            }
            val flags = runs.readUnsignedByte()
            if (flags == 0) continue
            var length = flags and 0x3F
            if (flags and 0x40 != 0) length = (length shl 8) or runs.readUnsignedByte()
            val end = minOf(i + length, pixels.size)
            pixels.fill(palette[if (flags and 0x80 != 0) runs.readUnsignedByte() else 0], i, end)
            i = end
        }
        return pixels
    }
}
