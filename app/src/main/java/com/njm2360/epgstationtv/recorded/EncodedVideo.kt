package com.njm2360.epgstationtv.recorded

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.ExtractorsFactory
import com.njm2360.epgstationtv.data.Recorded
import com.njm2360.epgstationtv.data.VideoFile
import com.njm2360.epgstationtv.player.BroadcastTsExtractorsFactory
import com.njm2360.epgstationtv.ui.showMenu

/** 再生するファイルを選ばせる。1つの場合は選ばせずに渡す */
fun Context.chooseVideoFile(r: Recorded, onChoose: (VideoFile) -> Unit) {
    r.videoFiles.singleOrNull()?.let { return onChoose(it) }
    showMenu("ファイル選択", r.videoFiles.map { it.name to { onChoose(it) } }, focus = r.videoFiles.indexOfFirst { it.isTs }.coerceAtLeast(0))
}

/** エンコード済みのファイル用。コンテナは中身から見分ける。TSのままエンコードしたファイルには放送の字幕が残るので、録画したTSと同じく読む */
@OptIn(UnstableApi::class)
class EncodedExtractorsFactory : ExtractorsFactory {
    override fun createExtractors() = BroadcastTsExtractorsFactory(recording = false).createExtractors() +
        DefaultExtractorsFactory().setSubtitleParserFactory(EncodedCaptionParserFactory()).createExtractors()
}
