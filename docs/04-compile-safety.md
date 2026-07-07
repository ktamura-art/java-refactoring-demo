# コンパイル時安全性の実証（型による網羅性検査）

After では「見出し／アイテムのどちらかを処理し忘れる」ことが**実行時ではなくコンパイル時**に防がれる。
`ListItem` が `sealed`（実装は `Section` / `Item` に限定）なので、`switch` が全ケースを
網羅していないと **javac がコンパイルを拒否**する。

## 再現

`after/…/ui/RowRenderer.java` の `switch` から `Item` のケースを削除して `javac` すると：

```text
RowRenderer.java:6: エラー: switch式がすべての可能な入力値をカバーしていません
        return switch (item) {
               ^
エラー1個
```

（English locale: `error: the switch statement does not cover all possible input values`）

## Before との対比

| | Before | After |
|---|--------|-------|
| 分岐 | `if (o instanceof String) … else if (o instanceof Shop) …` | `switch (item) { case Section … case Item … }` |
| 種別追加を忘れたら | **無言で `return ""`** に落ちる（実行時バグ） | **コンパイルが通らない**（その場で気づく） |
| 保証者 | レビュアーの目視 | コンパイラ |

「網羅性を人間の注意力に頼らない」ことが、型で機械的に担保されている。
