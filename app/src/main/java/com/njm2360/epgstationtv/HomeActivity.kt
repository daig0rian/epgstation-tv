package com.njm2360.epgstationtv

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {

    private val items = listOf(
        "番組表" to EpgActivity::class.java,
        "録画一覧" to RecordedListActivity::class.java,
        "予約一覧" to ReserveListActivity::class.java,
    )
    private var cursor = 1
    private val tiles = mutableListOf<TextView>()
    private val worker = Worker(this, "Settings")
    private val repeatThrottle = KeyRepeatThrottle()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
        items.forEach { (name, _) ->
            val tile = label(30f).apply {
                text = name
                gravity = Gravity.CENTER
            }
            tiles += tile
            row.addView(tile, LinearLayout.LayoutParams(dp(200), dp(130)).apply { setMargins(dp(14), 0, dp(14), 0) })
        }
        val version = label(HEADER_TEXT_SP, MARK_GREY).apply { text = "Ver ${BuildConfig.VERSION_NAME}" }
        setContentView(screen(header(screenTitle("ホーム"), version), row, keyGuide(Key.OK to "決定", Key.MENU to "設定", Key.BACK to "終了")))
        render()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN) return super.dispatchKeyEvent(event)
        if (!repeatThrottle.accept(event)) return true
        when (event.keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> if (cursor > 0) cursor--
            KeyEvent.KEYCODE_DPAD_RIGHT -> if (cursor < items.size - 1) cursor++
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER ->
                if (Api.serverUrl.isEmpty()) openSettings() else startActivity(Intent(this, items[cursor].second))
            KeyEvent.KEYCODE_MENU -> openSettings()
            else -> return super.dispatchKeyEvent(event)
        }
        render()
        return true
    }

    private fun render() {
        tiles.forEachIndexed { i, tile ->
            tile.background = rounded(if (i == cursor) CURSOR_COLOR else ROW_COLOR, 6, ROW_LINE_COLOR)
        }
    }

    private fun openSettings() {
        var refresh = {}
        val rows = listOf(
            SettingRow("サーバーURL", { Api.serverUrl.ifEmpty { "未設定" } }),
            SettingRow("CA証明書", { if (Api.hasCa) "取り込み済み" else "なし" }),
        )
        refresh = showSettings("設定", null, rows) { i ->
            if (i == 0) showInput("サーバーURL", Api.serverUrl.ifEmpty { "https://" }) {
                if (Api.setServerUrl(it)) refresh() else toast("URLが正しくありません")
            } else showInput("CA証明書URL", "http://") { url ->
                worker.execute {
                    val ok = try {
                        Api.importCa(url)
                        true
                    } catch (e: Exception) {
                        Log.e("Settings", "import ca failed", e)
                        false
                    }
                    worker.post {
                        refresh()
                        toast(if (!ok) "CA証明書を取り込めません" else if (url.isBlank()) "CA証明書を削除しました" else "CA証明書を取り込みました")
                    }
                }
            }
            false
        }
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()
}
