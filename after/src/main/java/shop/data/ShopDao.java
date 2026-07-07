package shop.data;

import java.util.List;

/** AFTER — 取得の抽象。実装を差し替えられる＝テストでモック可能（C4 解消）。 */
public interface ShopDao {
    List<Shop> queryAllShops();
}
