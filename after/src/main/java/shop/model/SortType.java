package shop.model;

import java.util.Comparator;

/** AFTER — マジックナンバー(0/1/2)を廃止（C5 解消）。並び順の定義も型に持たせる。 */
public enum SortType {
    RECOMMENDED(Comparator.comparingLong(ListItem.Item::id)),
    NAME(Comparator.comparing(ListItem.Item::name)),
    NEWEST(Comparator.comparingLong(ListItem.Item::createdAt).reversed());

    private final Comparator<ListItem.Item> comparator;

    SortType(Comparator<ListItem.Item> comparator) {
        this.comparator = comparator;
    }

    public Comparator<ListItem.Item> comparator() {
        return comparator;
    }
}
