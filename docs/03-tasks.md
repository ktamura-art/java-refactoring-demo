# タスク分解書（Doc-First / Phase 3）— AIへの依頼の共通言語

各タスクは独立してレビュー可能。完了条件＝「ビルドが通る＋対応する Unit Test が緑」。

- [x] T1 型定義：`ListItem`(sealed) / `SortType`(enum) / `ScreenUiState`(sealed)
- [x] T2 データ層：`Shop` / `ShopDao` / `ShopRepository`（取得のみ）
- [x] T3 構築ロジック：見出し差し込みを `buildItems()` に集約（C3 重複排除）
- [x] T4 状態管理：`ShopListViewModel`（load / search / sort が不変状態を返す）
- [x] T5 描画：`RowRenderer` を `switch` パターンマッチで実装（網羅性検査）
- [x] T6 テスト：`ShopListViewModelTest`（正常/検索/並び替え/境界/空）
