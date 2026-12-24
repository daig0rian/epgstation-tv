# epgstation-tv 自家版

[njm2360/epgstation-tv](https://github.com/njm2360/epgstation-tv)をフォークし、最新リリースに機能を追加した自家版です。フォーク元の新しいリリースに追従しながら開発しています。

基本の機能、動作環境、使い方は[フォーク元のREADME](https://github.com/njm2360/epgstation-tv#readme)を参照してください。

## 方針

フォーク元との差分をなるべく増やさず、フォーク元に貢献することを優先します。

- フォーク元の方針に合う変更は、プルリクエストとしてフォーク元に送ります。
- フォーク元の方針に合わず、貢献にならない機能は、自家版にのみ追加します。

## フォーク元との違い

フォーク元のv0.7.0に次の機能を追加しています。「提案中」の機能は取り込まれるとフォーク元の機能になります。

| 追加した機能 | フォーク元への提案 |
| --- | --- |
| メニューキーの無いAndroid TVでも、設定とサブメニューを開ける | **提案中**<br>フォーク元の[PR #6](https://github.com/njm2360/epgstation-tv/pull/6)がレビュー待ち |
| エンコード済みの録画も再生できる。ビデオファイルが2つ以上ある録画では、再生するファイルを選択できる（[#3](https://github.com/daig0rian/epgstation-tv/pull/3)） | **自家版のみ**<br>フォーク元は[録画のTSをそのまま再生する方針](https://github.com/njm2360/epgstation-tv/blob/develop/CONTRIBUTING.md#方針)のため |
