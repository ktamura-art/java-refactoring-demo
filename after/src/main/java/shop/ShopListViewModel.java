package shop;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import shop.data.Shop;
import shop.data.ShopRepository;
import shop.model.ListItem;
import shop.model.ScreenUiState;
import shop.model.SortType;

/**
 * AFTER — 状態管理の責務（絞り込み・並び替え）。
 * 保持するのは「元データ・検索語・ソート種別」の最小限のみ。
 * 画面状態は毎回 buildState() で再計算して不変インスタンスを返す（C2 解消）。
 */
public class ShopListViewModel {

    private final ShopRepository repository;

    // 保持する状態はこれだけ（派生フラグは持たない）
    private List<Shop> source = List.of();
    private String searchText = "";
    private SortType sortType = SortType.RECOMMENDED;

    public ShopListViewModel(ShopRepository repository) {
        this.repository = repository;
    }

    public ScreenUiState load() {
        source = repository.findAll();
        return buildState();
    }

    public ScreenUiState onSearch(String text) {
        this.searchText = text == null ? "" : text;
        return buildState();
    }

    public ScreenUiState onSortChanged(SortType type) {
        this.sortType = type;
        return buildState();
    }

    /** 現在の source / searchText / sortType から不変な画面状態を組み立てる。 */
    private ScreenUiState buildState() {
        // カテゴリ出現順を保ちつつ、カテゴリごとにグルーピング（見出しをまたがない）
        Map<String, List<Shop>> grouped = new LinkedHashMap<>();
        for (Shop s : source) {
            if (matchesSearch(s)) {
                grouped.computeIfAbsent(s.category(), k -> new ArrayList<>()).add(s);
            }
        }

        List<ListItem> items = buildItems(grouped);   // ← C3: 見出し構築は唯一ここだけ

        if (items.isEmpty()) {
            return new ScreenUiState.Empty(sortType);
        }
        return searchText.isEmpty()
                ? new ScreenUiState.Content(items, sortType)
                : new ScreenUiState.TextSearch(searchText, items, sortType);
    }

    /**
     * カテゴリ見出しを差し込みながら ListItem 列を作る（唯一の実装 = 重複ゼロ）。
     * 並び替えは各カテゴリ内のアイテムにのみ適用する（見出しをまたがない）。
     */
    private List<ListItem> buildItems(Map<String, List<Shop>> grouped) {
        List<ListItem> result = new ArrayList<>();
        for (Map.Entry<String, List<Shop>> entry : grouped.entrySet()) {
            result.add(new ListItem.Section(entry.getKey()));
            entry.getValue().stream()
                    .map(ShopListViewModel::toItem)
                    .sorted(sortType.comparator())
                    .forEach(result::add);
        }
        return result;
    }

    private boolean matchesSearch(Shop s) {
        // 空文字なら contains("") が常に true になるため、早期returnは不要。
        // （PITのミューテーションテストで「等価な冗長分岐」として検出され削除）
        return s.name().toLowerCase(Locale.ROOT)
                .contains(searchText.toLowerCase(Locale.ROOT));
    }

    private static ListItem.Item toItem(Shop s) {
        return new ListItem.Item(s.id(), s.name(), s.category(), s.itemCount(), s.createdAt());
    }
}
