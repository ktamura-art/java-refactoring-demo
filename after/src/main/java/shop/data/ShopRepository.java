package shop.data;

import java.util.List;

/** AFTER — データ取得の責務だけを持つ（C4 解消）。 */
public class ShopRepository {

    private final ShopDao dao;

    public ShopRepository(ShopDao dao) {
        this.dao = dao;
    }

    public List<Shop> findAll() {
        return dao.queryAllShops();
    }
}
