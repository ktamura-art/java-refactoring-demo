package shop.model;

import java.util.List;

/**
 * AFTER — 画面状態を1つの sealed 型に一元化（C2 解消）。
 * すべて不変(record)。状態は「更新」ではなく「新しいインスタンスに置き換える」。
 * isSearching / hasData のような派生フラグは持たない（型そのものが状態を表す）。
 */
public sealed interface ScreenUiState
        permits ScreenUiState.Content, ScreenUiState.TextSearch, ScreenUiState.Empty {

    SortType sortType();

    List<ListItem> items();

    /** 全件表示。 */
    record Content(List<ListItem> items, SortType sortType) implements ScreenUiState {}

    /** 検索絞り込み中（searchText は状態そのものが保持）。 */
    record TextSearch(String searchText, List<ListItem> items, SortType sortType)
            implements ScreenUiState {}

    /** 表示対象なし。 */
    record Empty(SortType sortType) implements ScreenUiState {
        @Override
        public List<ListItem> items() {
            return List.of();
        }
    }
}
