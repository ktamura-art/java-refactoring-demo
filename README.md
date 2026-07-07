# Doc-First リファクタリング デモ（純Java + JUnit）

レガシーな Java 画面クラスを **Doc-First**（設計書を先に完成させてから実装）で
型安全に作り直した before / after のサンプルと、ブラウザで動く比較デモ。

> 題材の着想元：ZOZO Tech Blog「Doc-First Fragment Refactoring」。
> 元記事の Android(Kotlin / Jetpack Compose) を、**純Java（sealed interface + record + switch）** に翻案しています。

## 🔗 デモ

GitHub Pages：**https://ktamura-art.github.io/java-refactoring-demo/**

- 課題カード C1〜C5 をクリックすると、該当コード行がハイライト
- タブ（画面クラス / 型定義 / 描画 / JUnit）× Before/After トグルで比較
- 検索・並び替えを操作でき、「挙動は before/after で不変」を実演

## 題材

「公式ショップ一覧」画面。カテゴリ見出しとショップ項目を並べ、検索・並び替えを行う。

## リファクタリングで解消した課題

| # | 課題 | 種別 | After の解 |
|---|------|------|-----------|
| C1 | 見出しとアイテムが `List<Object>` に混在、instanceof＋キャスト | クラス設計 | `sealed interface` + `record`、`switch` で網羅性検査 |
| C2 | 派生可能なフラグを二重保持（`isSearching` 等） | 冗長な変数 | 不変な `ScreenUiState` に一元化 |
| C3 | 見出し構築ロジックが2箇所に重複 | 重複機能 | `buildItems()` の1箇所に集約 |
| C4 | DB取得・絞り込み・描画が1クラスに同居 | クラス設計 | Dao / Repository / ViewModel / Renderer に分割 |
| C5 | ソート種別が `int` のマジックナンバー | 型安全性 | `enum SortType`（比較器を内包） |

## 構成

```
docs/                     Doc-First の設計書
  01-spec.md              仕様調査・課題特定
  02-design.md            型設計・状態一元化・責務分割
  03-tasks.md             タスク分解
before/…/ShopListScreen.java     レガシー実装
after/…/                          リファクタ後
  model/  ListItem / ScreenUiState / SortType
  data/   Shop / ShopDao / ShopRepository
  ui/     RowRenderer
  ShopListViewModel.java
  test/   ShopListViewModelTest.java   (JUnit 5)
demo/index.html           ブラウザ比較デモ（外部依存なし）
```

## テストの実行（Java 17+ / JUnit 5）

`after/` を任意のビルドツール（Maven / Gradle）配下に置き、JUnit 5 で実行してください。
例（junit-platform-console-standalone を使う場合）:

```bash
cd after
javac -d out $(find src/main/java -name "*.java")
javac -d out -cp out:junit-platform-console-standalone.jar \
  $(find src/test/java -name "*.java")
java -jar junit-platform-console-standalone.jar \
  --class-path out --scan-class-path
```

## ライセンス

MIT
