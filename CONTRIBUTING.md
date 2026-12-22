# コントリビュート

## Pull Request

- 作業ブランチは`develop`から作成し、Pull Requestのマージ先は`develop`にする。`main`はリリース時のみ更新する
- Pull Requestはrebaseで取り込む。`develop`に更新があった場合は、マージせずに`develop`へrebaseする
- 動作を確認した端末とOSのバージョンをPull Requestに書く

## 方針

- 録画はTSをそのまま再生する。EPGStationのエンコードとトランスコードは使わない
- 大きな機能や設定の追加は、作る前にIssueで相談する

## コミットメッセージ

- 英語で書く
- 1行目は`対象: 変更の要約`の形の1文で、72文字以内にする。対象は変更した画面・モジュールの名前（`EpgGridView`、`ReserveList`など）

## ビルド

JDK 21とAndroid SDKを用意し、`./gradlew assembleDebug`を実行する。

コードの書式はCIがktlintで検査する。コミットの前に`./gradlew ktlintFormat`で整形する。
