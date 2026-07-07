package shop;

import java.util.List;

/** 疑似DB。static メソッドで直接呼ばれており、差し替え（テスト）が困難。 */
public class Database {
    public static List<Shop> queryAllShops() {
        return List.of(
                new Shop(1, "Sporty", "スポーツ", 120, 20240101),
                new Shop(2, "RunFast", "スポーツ", 80, 20240115),
                new Shop(3, "CafeMode", "カフェ", 45, 20240201),
                new Shop(4, "BeanHouse", "カフェ", 60, 20240210)
        );
    }
}
