# ミューテーションテスト（PIT）— テストが「本当にバグを殺せる」か

カバレッジは「コードが実行されたか」しか示さない。PIT はソースに**意図的な変異（バグ）**を注入し、
テストがそれを**検知して落ちる（＝殺す）**かを測る。殺せなければ、その行のテストは「通っているだけ」。

対象：ロジックを持つクラスのみ（`ShopListViewModel` / `RowRenderer` / `SortType`）。
変異セット：`STRONGER`。合格ライン：**mutation threshold 100%**（1つでも生き残ればCI失敗）。

```bash
./gradlew pitest
```

## PIT が実際に穴を見つけた（そして塞いだ）

初回の `STRONGER` 実行で **2体の変異が生き残った（92%）** → CIレッド。内訳は性質が異なり、両方に価値があった。

### ① 未テストの分岐（本物のテスト漏れ）
```
[SURVIVED] ShopListViewModel#onSearch:39
  RemoveConditionalMutator — replaced equality check with false
  対象: this.searchText = (text == null) ? "" : text;
```
`onSearch(null)` を一度もテストしていなかった。`null` を渡す経路が壊れても誰も気づかない状態。
→ **`search_null_isTreatedAsEmpty()` を追加**して変異を殺した。

### ② 等価な冗長分岐（デッドコードの発見）
```
[SURVIVED] ShopListViewModel#matchesSearch:85
  RemoveConditionalMutator — replaced equality check with false
  対象: if (searchText.isEmpty()) return true;
```
空文字なら `name.contains("")` が常に `true`。つまりこの早期returnは**あってもなくても同じ**（等価変異）。
テストで殺せる性質のものではなく、**消すべき冗長コード**だった。
→ **早期returnを削除**して分岐そのものを無くした（コードも短くなった）。

### 結果
```
>> Generated 22 mutations Killed 22 (100%)
>> Mutations with no coverage 0. Test strength 100%
BUILD SUCCESSFUL
```

## 何が示せたか
- テストは実行されるだけでなく、**注入したバグを実際に検知して落とせる**（test strength 100%）。
- PIT は「テスト漏れ」だけでなく「等価変異＝冗長コード」も炙り出し、**テストと設計の両方を鍛える**。
- 100% 未満で **CI が落ちる**ため、以後テストを弱めるとマージできない。
