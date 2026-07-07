package shop;

import java.util.List;

import shop.data.Shop;
import shop.data.ShopDao;

/** テスト用のインメモリ DAO（static Database に依存しない = C4 の恩恵）。 */
class FakeShopDao implements ShopDao {

    static final List<Shop> SAMPLE = List.of(
            new Shop(1, "Sporty", "スポーツ", 120, 20240101),
            new Shop(2, "RunFast", "スポーツ", 80, 20240115),
            new Shop(3, "CafeMode", "カフェ", 45, 20240201),
            new Shop(4, "BeanHouse", "カフェ", 60, 20240210)
    );

    private final List<Shop> data;

    FakeShopDao(List<Shop> data) {
        this.data = data;
    }

    @Override
    public List<Shop> queryAllShops() {
        return data;
    }
}
