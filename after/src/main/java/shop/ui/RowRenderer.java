package shop.ui;

import shop.model.ListItem;

/**
 * AFTER — 描画（C1 解消）。
 * switch のパターンマッチで型ごとに分岐。sealed のおかげで default 不要、
 * かつ ListItem に種別を足すと「網羅していない」とコンパイルエラーになる。
 * （BEFORE の instanceof + キャスト + "来ないはずの else" が消える）
 */
public final class RowRenderer {

    private RowRenderer() {}

    public static String render(ListItem item) {
        return switch (item) {
            case ListItem.Section section -> "== " + section.title() + " ==";
            case ListItem.Item shop -> shop.name() + " (" + shop.itemCount() + ")";
        };
    }
}
