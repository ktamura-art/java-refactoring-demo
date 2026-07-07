# 仕様調査書（Doc-First / Phase 1）

対象画面：**公式ショップ一覧**（レガシー Java 実装 `ShopListScreen`）

## 1. 画面の役割
- 公式ショップをカテゴリ見出し付きの一覧で表示する。
- 検索テキストによる絞り込み（部分一致・大文字小文字無視）。
- 並び替え：おすすめ / 名前順 / 新着順。

## 2. 現状のデータフロー（As-Is）
```
Database.queryAllShops()
   ↓
allData : List<Object>   ← カテゴリ見出し(String) と Shop が混在
   ↓ applyFilter / applySort
displayData : List<Object>  ← 描画対象。行ごとに instanceof でキャスト
   ↓
renderRow(index)  ← String か Shop かを判定して文字列化
```

## 3. 洗い出した課題（リファクタリングの根拠）
| # | 課題 | 種別 |
|---|------|------|
| C1 | 見出し(String)とアイテム(Shop)が同じ `List<Object>` に混在。行描画のたびに `instanceof`＋キャストが必要で型安全性がない | クラス設計 |
| C2 | `searchText` と `currentSearchText`、`isSearching`（=searchTextが空か）、`hasData`（=リストが空か）が**派生可能な状態を二重に保持**している | 冗長な変数 |
| C3 | 「カテゴリ見出しを差し込みながらリストを組み立てる」ロジックが `loadData` と `applyFilter` の**2箇所に重複** | 重複機能 |
| C4 | データ取得(DB)・絞り込み・並び替え・描画が1クラスに同居（責務過多） | クラス設計 |
| C5 | ソート種別が `int`（0/1/2）のマジックナンバー | 型安全性 |

## 4. 保証すべき振る舞い（リファクタ後も不変）
- 検索空文字 → 全件（見出し付き）を表示。
- 検索あり → 一致アイテムのみ。ヒットしたカテゴリの見出しだけ残す。
- 並び替えは見出しをまたがず、各カテゴリ内のアイテムに適用。
