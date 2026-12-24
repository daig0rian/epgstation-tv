package com.njm2360.epgstationtv.data

import org.json.JSONObject

/** 録画のファイル。[name]は、録画したTSでは「TS」、エンコード済みではEPGStationのエンコード設定の名前。[isTs]は録画したTSか */
class VideoFile(val id: Int, val name: String, val isTs: Boolean, val size: Long)

fun parseVideoFiles(recorded: JSONObject): List<VideoFile> {
    val files = recorded.optJSONArray("videoFiles") ?: return emptyList()
    return (0 until files.length()).map { files.getJSONObject(it) }
        .map { VideoFile(it.getInt("id"), it.getString("name"), it.getString("type") == "ts", it.optLong("size")) }
}

/** 選ばない場合に再生するファイル。TSを優先する */
val List<VideoFile>.default get() = firstOrNull { it.isTs } ?: firstOrNull()

/** 続けて再生する次の番組のファイル。今のファイルと同じ名前のものを優先する */
fun List<VideoFile>.like(name: String?) = firstOrNull { it.name == name } ?: default
