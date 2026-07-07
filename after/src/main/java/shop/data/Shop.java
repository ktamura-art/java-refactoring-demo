package shop.data;

/** AFTER — 不変のドメインモデル（record）。 */
public record Shop(long id, String name, String category, int itemCount, long createdAt) {}
