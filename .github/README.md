# epgstation-tv 自家版

[njm2360/epgstation-tv](https://github.com/njm2360/epgstation-tv)をフォークし、最新リリースに機能を追加した自家版です。フォーク元の新しいリリースに追従しながら開発しています。

基本の機能、動作環境、使い方は[フォーク元のREADME](https://github.com/njm2360/epgstation-tv#readme)を参照してください。

## インストール

[リリース](https://github.com/daig0rian/epgstation-tv/releases)からAPKをダウンロードしてください。フォーク元のアプリとは別のアプリなので、並べてインストールできます。設定は引き継がれません。

アプリ内の更新通知には対応していません。自家版の不具合は、フォーク元に報告しないでください。

## 方針

フォーク元との差分をなるべく増やさず、フォーク元に貢献することを優先します。

- フォーク元の方針に合う変更は、プルリクエストとしてフォーク元に送ります。
- フォーク元の方針に合わず、貢献にならない機能は、自家版にのみ追加します。

## フォーク元との違い

フォーク元のv0.7.0に次の機能を追加しています。

| 機能 | 内容 | フォーク元へのPR | 自家版のPR | 差分 |
| --- | --- | --- | --- | --- |
| **Android TV対応** | メニューキーの無いリモコンでも、設定とサブメニューを開ける | [#6](https://github.com/njm2360/epgstation-tv/pull/6)<br>提案中 | [#1](https://github.com/daig0rian/epgstation-tv/pull/1) | [80415bc](https://github.com/daig0rian/epgstation-tv/commit/80415bc60655a116e9af809da05c16868c56c57f)<br>[22c5d2c](https://github.com/daig0rian/epgstation-tv/commit/22c5d2c3f552c87a07b486a3ca67f5951ef80f9e) |
| **エンコード済みの再生** | TSを消した録画も、エンコード済みのファイルで視聴できる。両方ある録画では、見たい方を選べる | なし | [#3](https://github.com/daig0rian/epgstation-tv/pull/3) | [5d0d3cc](https://github.com/daig0rian/epgstation-tv/commit/5d0d3cc37ee7a0ef3a5cac7686993f428504c4cb) |
| **画像字幕対応** | 画像字幕（PGS）のあるMKVでは、放送独自の記号が「□」にならず、ルビも放送と同じ位置で読める | なし | [#5](https://github.com/daig0rian/epgstation-tv/pull/5) | [4552ce3](https://github.com/daig0rian/epgstation-tv/commit/4552ce3aef4afbc7ba67a639672380460be06838) |

フォーク元へのPRが「なし」の機能は、フォーク元の[録画のTSをそのまま再生する方針](https://github.com/njm2360/epgstation-tv/blob/develop/CONTRIBUTING.md#方針)に合わないため、自家版にのみ追加しています。
