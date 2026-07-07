# リファクタリング設計書（Doc-First / Phase 2）

課題 C1〜C5（→ `01-spec.md`）を、記事の思想「**型安全 / 状態一元化 / 責務分割**」で解消する。

## 1. 型設計（C1・C5 解消）
`Object` 混在をやめ、**sealed interface + record** で表現する（Java 17+）。
Kotlin の `sealed interface` + `data class` の純Java版であり、`switch` の**網羅性をコンパイラが検査**する。

```java
sealed interface ListItem permits ListItem.Section, ListItem.Item {
    record Section(String title) implements ListItem {}
    record Item(long id, String name, String category, int itemCount) implements ListItem {}
}

enum SortType { RECOMMENDED, NAME, NEWEST }   // マジックナンバー廃止
```

## 2. 状態の一元化（C2 解消）
派生可能なフラグ（`isSearching` / `hasData` / `currentSearchText`）を廃止し、
**イミュータブルな UI 状態**を1つの sealed 型に集約。状態は「置き換える」だけ。

```java
sealed interface ScreenUiState permits Content, TextSearch, Empty {
    SortType sortType();
    record Content(List<ListItem> items, SortType sortType) implements ScreenUiState {}
    record TextSearch(String searchText, List<ListItem> items, SortType sortType) implements ScreenUiState {}
    record Empty(SortType sortType) implements ScreenUiState {}
}
```

## 3. 責務分割（C3・C4 解消）
| レイヤ | クラス | 責務 |
|--------|--------|------|
| データ | `ShopDao` / `ShopRepository` | 取得のみ |
| ロジック | `ShopListViewModel` | 状態管理・絞り込み・並び替え |
| 構築 | `ListBuilder`（private helper） | 見出し差し込みを**1箇所に集約**（C3の重複を撲滅） |
| 描画 | `RowRenderer` | `switch` パターンマッチで型安全に文字列化 |

## 4. 段階移行の原則（記事準拠）
「常にビルドが通る状態を保つ」。型 → Repository → ViewModel → 描画 の順に、1機能ごとに Unit Test を添えて接続する。
