package shop.model;

/**
 * AFTER — 見出しとアイテムを型で区別（C1 解消）。
 * Kotlin の `sealed interface` + `data class` の純Java版。
 * permits により実装は Section / Item の2種に固定され、switch の網羅性を
 * コンパイラが検査できる（新しい種別を足すと switch がコンパイルエラーで漏れを教える）。
 */
public sealed interface ListItem permits ListItem.Section, ListItem.Item {

    /** カテゴリ見出し行。 */
    record Section(String title) implements ListItem {}

    /** ショップ行（不変）。 */
    record Item(long id, String name, String category, int itemCount, long createdAt)
            implements ListItem {}
}
