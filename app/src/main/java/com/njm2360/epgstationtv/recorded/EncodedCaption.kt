package com.njm2360.epgstationtv.recorded

import android.graphics.Color
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import androidx.annotation.OptIn
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.text.Cue
import androidx.media3.common.util.Consumer
import androidx.media3.common.util.UnstableApi
import androidx.media3.extractor.text.CuesWithTiming
import androidx.media3.extractor.text.DefaultSubtitleParserFactory
import androidx.media3.extractor.text.SubtitleParser
import androidx.media3.ui.PlayerView
import com.njm2360.epgstationtv.arib.AribCaption
import com.njm2360.epgstationtv.arib.AribCaptionChar
import com.njm2360.epgstationtv.arib.AribCaptionRegion
import com.njm2360.epgstationtv.arib.AribCaptionRenderer

/** エンコード済みのファイルの字幕を選び、シーク中の見え方を録画したTSに揃える。表示するかどうかは字幕の入・切に従う */
fun PlayerView.setUpEncodedCaptions() {
    val player = player!!
    // mp4の字幕には言語も既定の印も付いていないことがあり、そのままでは選ばれない
    player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
        .setPreferredTextLanguage("ja")
        .setSelectUndeterminedTextLanguage(true).build()
    // TSと違い、シークのたびに移動先の字幕が映像より先に出る。映像が止まったまま字幕だけが切り替わらないように、再生が動き出すまで隠す
    subtitleView?.alpha = 0f
    player.addListener(object : Player.Listener {
        // 文字の字幕では、放送局が独自に作った記号が「□」になる。画像の字幕があれば、そちらを選ぶ
        override fun onTracksChanged(tracks: Tracks) {
            val image = tracks.groups.firstOrNull { it.getTrackFormat(0).codecs == MimeTypes.APPLICATION_PGS } ?: return
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                .setOverrideForType(TrackSelectionOverride(image.mediaTrackGroup, 0)).build()
        }

        override fun onPositionDiscontinuity(oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int) {
            if (reason == Player.DISCONTINUITY_REASON_SEEK) subtitleView?.alpha = 0f
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) subtitleView?.alpha = 1f
        }
    })
}

/** tx3g形式の字幕を、放送の字幕と同じ書体・大きさ・背景で描く。PGSは専用のパーサーで読み、ほかの形式の字幕はそのまま渡す */
@OptIn(UnstableApi::class)
class EncodedCaptionParserFactory : SubtitleParser.Factory {
    private val base = DefaultSubtitleParserFactory()

    override fun supportsFormat(format: Format) = base.supportsFormat(format)

    override fun getCueReplacementBehavior(format: Format) = base.getCueReplacementBehavior(format)

    override fun create(format: Format): SubtitleParser = when (format.sampleMimeType) {
        MimeTypes.APPLICATION_TX3G -> EncodedCaptionParser(base.create(format))
        MimeTypes.APPLICATION_PGS -> PgsCaptionParser()
        else -> base.create(format)
    }
}

@OptIn(UnstableApi::class)
private class EncodedCaptionParser(private val parser: SubtitleParser) : SubtitleParser {
    private val renderer = AribCaptionRenderer()

    override fun parse(data: ByteArray, offset: Int, length: Int, outputOptions: SubtitleParser.OutputOptions, output: Consumer<CuesWithTiming>) =
        parser.parse(data, offset, length, outputOptions) { timed ->
            val cues = timed.cues.mapNotNull { cue -> renderer.render(toAribCaption(cue.text ?: "", timed.startTimeUs)) }
            output.accept(CuesWithTiming(cues, timed.startTimeUs, timed.durationUs))
        }

    override fun reset() = parser.reset()

    override fun getCueReplacementBehavior() = parser.cueReplacementBehavior

    /** rigaya版Amatsukazeで作ったmp4の字幕には位置の情報が無いので、各行を中央に寄せ、放送の字幕の一番下の行と同じ高さから上に積む */
    private fun toAribCaption(text: CharSequence, timeUs: Long): AribCaption {
        val lines = splitLines(text)
        val regions = lines.mapIndexed { i, line ->
            val width = line.sumOf { it.width }
            var x = (PLANE_WIDTH - width) / 2
            val y = BOTTOM - LINE_HEIGHT * (lines.size - i)
            AribCaptionRegion(x, y, LINE_HEIGHT, isRuby = false).also { region ->
                region.width = width
                for (c in line) {
                    region.chars += AribCaptionChar(
                        AribCaptionChar.Type.TEXT, c.codepoint, puaCodepoint = 0, drcsCode = 0, x, y,
                        CHAR_SIZE, CHAR_SIZE, CHAR_SPACING, LINE_SPACING, charHorizontalScale = c.scale, charVerticalScale = 1f,
                        c.color, BACK_COLOR, strokeColor = 0, style = 0, enclosure = 0, flashing = false,
                    )
                    x += c.width
                }
            }
        }
        return AribCaption(timeUs, AribCaption.DURATION_INDEFINITE, clearScreen = true, PLANE_WIDTH, PLANE_HEIGHT, text.toString(), regions, emptyMap())
    }

    private class Letter(val codepoint: Int, val color: Int) {
        val scale = if (codepoint < 0x100 || codepoint in 0xFF61..0xFF9F) 0.5f else 1f
        val width = ((CHAR_SIZE + CHAR_SPACING) * scale).toInt()
    }

    /** 画面に収まらない行は折り返す */
    private fun splitLines(text: CharSequence): List<List<Letter>> {
        val lines = mutableListOf(mutableListOf<Letter>())
        var i = 0
        while (i < text.length) {
            val codepoint = Character.codePointAt(text, i)
            if (codepoint == '\n'.code) lines += mutableListOf<Letter>()
            else if (codepoint >= 0x20) {
                val color = (text as? Spanned)?.getSpans(i, i + 1, ForegroundColorSpan::class.java)?.lastOrNull()?.foregroundColor
                val letter = Letter(codepoint, color ?: Color.WHITE)
                if (lines.last().sumOf { it.width } + letter.width > MAX_LINE_WIDTH) lines += mutableListOf<Letter>()
                lines.last() += letter
            }
            i += Character.charCount(codepoint)
        }
        return lines.filter { it.isNotEmpty() }
    }

    /** 単位は字幕プレーンのdot。放送の字幕の標準の値 */
    private companion object {
        const val PLANE_WIDTH = 960
        const val PLANE_HEIGHT = 540
        const val CHAR_SIZE = 36
        const val CHAR_SPACING = 4
        const val LINE_SPACING = 24
        const val LINE_HEIGHT = CHAR_SIZE + LINE_SPACING
        const val BOTTOM = 509

        /** 全角22文字 */
        const val MAX_LINE_WIDTH = 880

        /** 放送の字幕の背景に使われる半透明の黒 */
        const val BACK_COLOR = 0x80000000.toInt()
    }
}
