package com.njm2360.epgstationtv

import android.app.Application

// プロセス再生成後はホーム以外の画面から始まることがあるので、Activityより先に設定を読む
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Api.load(this)
    }
}
