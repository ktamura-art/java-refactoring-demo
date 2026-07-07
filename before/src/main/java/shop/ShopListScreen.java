package shop;

import java.util.ArrayList;
import java.util.List;

/**
 * BEFORE（レガシー）— 公式ショップ一覧画面。
 *
 * 課題:
 *   C1: 見出し(String)とアイテム(Shop)が同じ List<Object> に混在 → instanceof/キャスト地獄
 *   C2: 派生可能なフラグ(isSearching / hasData / currentSearchText)を二重保持
 *   C3: 「見出しを差し込みながら組み立てる」ロジックが loadData と applyFilter に重複
 *   C4: DB取得・絞り込み・並び替え・描画が1クラスに同居（責務過多）
 *   C5: sortType が int のマジックナンバー(0/1/2)
 */
public class ShopListScreen {

    // --- C1: 型が Object。見出しとアイテムが混在する ---
    protected List<Object> allData = new ArrayList<>();      // フィルタ前の控え
    protected List<Object> displayData = new ArrayList<>();  // 描画対象

    // --- C2: 派生できるのに保持している冗長な状態 ---
    protected String searchText = "";
    protected String currentSearchText = "";  // searchText と実質重複
    protected boolean isSearching = false;     // = !searchText.isEmpty() で判る
    protected boolean hasData = false;         // = !allData.isEmpty() で判る

    // --- C5: マジックナンバー(0=おすすめ,1=名前,2=新着) ---
    protected int sortType = 0;

    /** DB直接アクセス（C4: データ取得の責務が画面クラスに同居） */
    public void loadData() {
        allData.clear();
        List<Shop> shops = Database.queryAllShops();

        // C3: 見出し差し込みロジック（その1）
        String currentCategory = null;
        for (Shop s : shops) {
            if (!s.category.equals(currentCategory)) {
                allData.add(s.category);      // String を「見出し」として突っ込む
                currentCategory = s.category;
            }
            allData.add(s);                   // Shop を「アイテム」として突っ込む
        }

        hasData = !allData.isEmpty();
        applyFilter();
    }

    /** 検索絞り込み */
    public void applyFilter() {
        displayData.clear();

        if (searchText == null || searchText.isEmpty()) {
            displayData.addAll(allData);
            isSearching = false;
            currentSearchText = "";
            return;
        }

        isSearching = true;
        currentSearchText = searchText;

        // C3: 見出し差し込みロジック（その2）— loadData とほぼ同じ処理が重複
        String currentCategory = null;
        for (Object o : allData) {
            if (o instanceof Shop) {                    // C1: キャストが必要
                Shop s = (Shop) o;
                if (s.name.toLowerCase().contains(searchText.toLowerCase())) {
                    if (!s.category.equals(currentCategory)) {
                        displayData.add(s.category);
                        currentCategory = s.category;
                    }
                    displayData.add(s);
                }
            }
        }
    }

    /** 描画（C1: 行ごとに型判定＋キャスト） */
    public String renderRow(int index) {
        Object item = displayData.get(index);
        if (item instanceof String) {
            return "== " + item + " ==";
        } else if (item instanceof Shop) {
            Shop s = (Shop) item;
            return s.name + " (" + s.itemCount + ")";
        }
        return "";  // ← どの型も来ないはずだが、コンパイラは保証してくれない
    }

    public void setSearchText(String text) {
        this.searchText = text;
        applyFilter();
    }

    public int rowCount() {
        return displayData.size();
    }
}
