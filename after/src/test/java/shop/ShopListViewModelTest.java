package shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import shop.data.Shop;
import shop.data.ShopRepository;
import shop.model.ListItem;
import shop.model.ScreenUiState;
import shop.model.SortType;
import shop.ui.RowRenderer;

/**
 * 設計書(01-spec.md §4 / 02-design.md)から導出したテスト観点：
 *   正常系 / 検索 / 並び替え / 境界(部分一致・大小無視) / 空。
 */
class ShopListViewModelTest {

    private ShopListViewModel newViewModel() {
        return newViewModel(FakeShopDao.SAMPLE);
    }

    private ShopListViewModel newViewModel(List<Shop> data) {
        return new ShopListViewModel(new ShopRepository(new FakeShopDao(data)));
    }

    @Test
    @DisplayName("正常系：load で見出し付きの全件が Content になる")
    void load_returnsContentWithSections() {
        ScreenUiState state = newViewModel().load();

        ScreenUiState.Content content = assertInstanceOf(ScreenUiState.Content.class, state);
        // スポーツ見出し + 2件, カフェ見出し + 2件 = 6行
        assertEquals(6, content.items().size());
        assertInstanceOf(ListItem.Section.class, content.items().get(0));
        assertEquals("スポーツ", ((ListItem.Section) content.items().get(0)).title());
    }

    @Test
    @DisplayName("検索：一致アイテムのみ + ヒットしたカテゴリの見出しだけ残る")
    void search_keepsOnlyMatchingCategorySections() {
        ShopListViewModel vm = newViewModel();
        vm.load();

        ScreenUiState state = vm.onSearch("cafe");
        ScreenUiState.TextSearch search =
                assertInstanceOf(ScreenUiState.TextSearch.class, state);

        assertEquals("cafe", search.searchText());
        // カフェ見出し + CafeMode の2行のみ（スポーツ見出しは消える）
        assertEquals(2, search.items().size());
        assertEquals("カフェ", ((ListItem.Section) search.items().get(0)).title());
        assertEquals("CafeMode", ((ListItem.Item) search.items().get(1)).name());
    }

    @Test
    @DisplayName("境界：検索は大文字小文字を無視し部分一致する")
    void search_isCaseInsensitivePartialMatch() {
        ShopListViewModel vm = newViewModel();
        vm.load();

        ScreenUiState state = vm.onSearch("RUN");
        long items = state.items().stream()
                .filter(i -> i instanceof ListItem.Item)
                .count();
        assertEquals(1, items);
        assertEquals("RunFast",
                ((ListItem.Item) state.items().get(1)).name());
    }

    @Test
    @DisplayName("並び替え：NAME はカテゴリ内で名前順、見出しはまたがない")
    void sort_byName_withinCategory() {
        ShopListViewModel vm = newViewModel();
        vm.load();

        ScreenUiState state = vm.onSortChanged(SortType.NAME);
        List<ListItem> items = state.items();

        // スポーツ内: RunFast → Sporty（名前昇順）。見出しは先頭のまま。
        assertEquals("スポーツ", ((ListItem.Section) items.get(0)).title());
        assertEquals("RunFast", ((ListItem.Item) items.get(1)).name());
        assertEquals("Sporty", ((ListItem.Item) items.get(2)).name());
    }

    @Test
    @DisplayName("並び替え：NEWEST はカテゴリ内で新着（createdAt降順）")
    void sort_byNewest_withinCategory() {
        ShopListViewModel vm = newViewModel();
        vm.load();

        ScreenUiState state = vm.onSortChanged(SortType.NEWEST);
        List<ListItem> items = state.items();

        // スポーツ内: RunFast(20240115) → Sporty(20240101) の新着降順
        assertEquals("スポーツ", ((ListItem.Section) items.get(0)).title());
        assertEquals("RunFast", ((ListItem.Item) items.get(1)).name());
        assertEquals("Sporty", ((ListItem.Item) items.get(2)).name());
    }

    @Test
    @DisplayName("境界：onSearch(null) は空検索と同じ扱い（全件Content）")
    void search_null_isTreatedAsEmpty() {
        ShopListViewModel vm = newViewModel();
        vm.load();

        ScreenUiState state = vm.onSearch(null);
        ScreenUiState.Content content =
                assertInstanceOf(ScreenUiState.Content.class, state);
        assertEquals(6, content.items().size());
    }

    @Test
    @DisplayName("空：一致なしなら Empty で items は空")
    void search_noMatch_returnsEmpty() {
        ShopListViewModel vm = newViewModel();
        vm.load();

        ScreenUiState state = vm.onSearch("該当なし");
        assertInstanceOf(ScreenUiState.Empty.class, state);
        assertTrue(state.items().isEmpty());
    }

    @Test
    @DisplayName("描画：Section と Item が型安全に文字列化される")
    void renderer_formatsBySealedType() {
        assertEquals("== スポーツ ==",
                RowRenderer.render(new ListItem.Section("スポーツ")));
        assertEquals("Sporty (120)",
                RowRenderer.render(new ListItem.Item(1, "Sporty", "スポーツ", 120, 20240101)));
    }
}
