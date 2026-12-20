# epgstation-tv

[EPGStation](https://github.com/l3tnun/EPGStation) v2 を Fire TV のリモコンで操作するためのクライアントアプリです。番組表から予約し、録画を再生できます。

| 録画の再生 | 番組表 |
|:-:|:-:|
| ![録画の再生](https://github.com/user-attachments/assets/10d1bdd8-6acc-4a2a-94e8-61adb6c46931) | ![番組表](https://github.com/user-attachments/assets/755e425e-216d-4491-8311-46e8b0d00203) |
| 録画一覧 | 番組内容 |
| ![録画一覧](https://github.com/user-attachments/assets/2d170ce0-bb51-4e85-84aa-f1e247fa6905) | ![番組内容](https://github.com/user-attachments/assets/bbbe7f0f-162c-49e3-aabd-1d6e3f54065e) |
| 予約一覧 | 録画の内容確認 |
| ![予約一覧](https://github.com/user-attachments/assets/06c4a8ab-5b2f-4396-97f2-c417ef0e81ca) | ![録画内容確認](https://github.com/user-attachments/assets/35189c65-d3fd-4ab8-b033-08871acd60a6) |

## 機能

- 番組表から番組を予約できます。ワンタッチ予約と毎週予約に対応し、予約の修正と取り消しもできます。番組表に表示するのは地上波だけです
- 予約が重なった場合は、時間帯の重なる予約を一覧で表示します。いずれかを取り消してチューナーが空くと、予約できなかった番組を自動で予約し直します
- 録画一覧はジャンルごとのタブで絞り込めます。シリーズはまとめて表示し、未視聴の印、プロテクト、消去にも対応しています
- 録画はつづきから再生できます。早送り・早戻しはキーを押すたびに速くなり、左右キーで 10 秒戻し・30 秒送りができます

BS/CS、ライブ視聴、番組検索、キーワード予約の作成には対応していません。キーワード予約は EPGStation の Web 画面で作成してください。作成した予約は、予約一覧に「おまかせ予約」として表示されます。

## 動作環境

EPGStation v2 と、Fire OS 7（Android 9）以降の Fire TV で動作します。動作を確認したのは Fire TV Stick 4K Max（第2世代）のみです。

EPGStation の設定 `needToReplaceEnclosingCharacters` は既定の `true` のままにしてください。アプリは「[字]」のように置き換えられた記号を囲み文字で表示します。`false` の場合は、番組名の記号が絵文字で表示されます。

録画の TS はサーバーでエンコードせずにそのまま再生するので、Fire TV に MPEG-2 のハードウェアデコーダが必要です。

## ビルド

JDK 21 と Android SDK を用意してください。足りない SDK コンポーネントは Gradle がビルド時に取得します。

```sh
./gradlew assembleDebug
```

## インストール

[Releases](../../releases) から APK をダウンロードします。ビルドした APK の場合は、APK のファイル名を `app/build/outputs/apk/debug/app-debug.apk` に読み替えてください。

Fire TV の開発者オプションで ADB デバッグを有効にしてから、PC で次のコマンドを実行します。

```sh
adb connect <Fire TV の IP アドレス>:5555
adb install epgstation-tv-<バージョン>.apk
```

更新する場合は、アンインストールしてからインストールします。Fire OS では `adb install -r` で更新すると、ホーム画面のアイコンが正しく表示されなることがあります。(要検証) `-k` を付けてアンインストールすると、設定は残ります。

```sh
adb shell pm uninstall -k com.njm2360.epgstationtv
adb install epgstation-tv-<バージョン>.apk
```

Releases の APK とビルドした APK は署名が異なります。一方からもう一方へ入れ替える場合は、`-k` を付けずにアンインストールしてください。設定は入力し直しになります。

## 設定

サーバー URL を設定するまでは、ホームでどの項目を選んでも設定画面が開きます。設定した後は、ホームでメニューキーを押すと開きます。

| 項目 | 内容 |
| --- | --- |
| サーバーURL | EPGStation の URL を `https://example.com/epgstation` の形式で入力します。`/api` は付けません |
| CA証明書 | プライベート CA の証明書を使うサーバーの場合に、CA 証明書ファイルを置いた http の URL を入力します。アプリはその CA を取り込み、以後は信頼します。空のまま決定すると、取り込んだ証明書を削除します |

設定はアプリのデータに保存されます。
