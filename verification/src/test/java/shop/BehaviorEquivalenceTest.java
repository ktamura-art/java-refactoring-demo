package shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import shop.data.ShopDao;
import shop.data.ShopRepository;
import shop.model.ScreenUiState;
import shop.ui.RowRenderer;

/**
 * 特性化テスト（Characterization / Golden-master）。
 *
 * リファクタリングの「壊れない」を証明する定石：
 *   旧実装 {@link ShopListScreen} と 新実装 {@link ShopListViewModel} を
 *   同一クラスパス上で実際に動かし、あらゆる検索入力に対して
 *   画面に描画される行文字列が完全に一致することを JVM 上で断言する。
 *
 * 入力は各ショップ名のあらゆる部分文字列（＋空・非ヒット）を機械生成し、
 * 網羅的に突き合わせる。JS 移植ではなく本物の before/after を比較している。
 */
class BehaviorEquivalenceTest {

    /** 旧実装の入力データ（static DB）を、そのまま新実装の DAO にも供給する。 */
    private static ShopListViewModel newViewModel() {
        // 旧実装が読むのと同一のデータを、新実装用の型(record)に変換して注入
        List<shop.Shop> legacy = shop.Database.queryAllShops();
        ShopDao dao = () -> legacy.stream()
                .map(s -> new shop.data.Shop(s.id, s.name, s.category, s.itemCount, s.createdAt))
                .toList();
        return new ShopListViewModel(new ShopRepository(dao));
    }

    /** 旧実装：loadData→setSearchText→renderRow を並べて描画結果を得る。 */
    private static List<String> legacyRows(String query) {
        ShopListScreen screen = new ShopListScreen();
        screen.loadData();
        screen.setSearchText(query);
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < screen.rowCount(); i++) {
            rows.add(screen.renderRow(i));
        }
        return rows;
    }

    /** 新実装：onSearch の返す不変状態を RowRenderer で描画する。 */
    private static List<String> newRows(String query) {
        ShopListViewModel vm = newViewModel();
        vm.load();
        ScreenUiState state = vm.onSearch(query);
        return state.items().stream().map(RowRenderer::render).toList();
    }

    @ParameterizedTest(name = "search=\"{0}\" → 旧実装と新実装の描画が一致")
    @MethodSource("searchInputs")
    @DisplayName("特性化：全入力で before / after の描画結果がバイト単位で一致する")
    void legacyAndRefactored_produceIdenticalRows(String query) {
        assertEquals(legacyRows(query), newRows(query),
                "検索 \"" + query + "\" で旧実装と新実装の出力が食い違いました");
    }

    /** ショップ名の全部分文字列＋空＋非ヒットを機械生成（重複排除）。 */
    static Set<String> searchInputs() {
        Set<String> inputs = new LinkedHashSet<>();
        inputs.add("");        // 全件
        inputs.add("zzz");     // 非ヒット
        inputs.add("該当なし");
        inputs.add(" ");       // 空白
        for (shop.Shop s : shop.Database.queryAllShops()) {
            String name = s.name;
            for (int i = 0; i < name.length(); i++) {
                for (int j = i + 1; j <= name.length(); j++) {
                    inputs.add(name.substring(i, j));          // そのまま
                    inputs.add(name.substring(i, j).toUpperCase()); // 大文字化（大小無視の検証）
                    inputs.add(name.substring(i, j).toLowerCase());
                }
            }
        }
        return inputs;
    }
}
