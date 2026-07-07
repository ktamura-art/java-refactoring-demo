package shop;

/** レガシー側の可変データクラス（public フィールド直アクセス）。 */
public class Shop {
    public long id;
    public String name;
    public String category;
    public int itemCount;
    public long createdAt;

    public Shop(long id, String name, String category, int itemCount, long createdAt) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.itemCount = itemCount;
        this.createdAt = createdAt;
    }
}
