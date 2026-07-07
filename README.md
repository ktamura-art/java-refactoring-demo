# Doc-First リファクタリング デモ（純Java + JUnit）

[![CI](https://github.com/ktamura-art/java-refactoring-demo/actions/workflows/ci.yml/badge.svg)](https://github.com/ktamura-art/java-refactoring-demo/actions/workflows/ci.yml)

レガシーな Java 画面クラスを **Doc-First**（設計書を先に完成させてから実装）で
型安全に作り直した before / after のサンプル。**「壊れないこと」を実JVM上のテストで証明**する。

> 題材の着想元：ZOZO Tech Blog「Doc-First Fragment Refactoring」。
> 元記事の Android(Kotlin / Jetpack Compose) を、**純Java（sealed interface + record + switch）** に翻案。

## 実現可能性の証拠（エンジニア向け）

「良くなった」ではなく「**安全に作り直せた**」を、検証可能な形で示す。

1. **特性化テスト（characterization test）** — `verification/…/BehaviorEquivalenceTest.java`
   旧実装 `ShopListScreen` と 新実装 `ShopListViewModel` を**同一クラスパス上で実際に動かし**、
   ショップ名の全部分文字列（＋空・非ヒット・大小変化）を機械生成した**約300入力すべて**で、
   描画される行文字列が**バイト単位で一致**することを断言。JS 移植ではなく本物の before/after を比較。
2. **ミューテーションテスト（PIT）** — テストが「実際にバグを殺せるか」を検証。
   ロジック層で **test strength 100%（22/22変異をkill・STRONGERセット）**、閾値100%未満はCI失敗。
   PITが実際にテスト漏れ1件と冗長コード1件を炙り出し、両方を修正した経緯は
   → [`docs/05-mutation-testing.md`](docs/05-mutation-testing.md)。
3. **CIで実 `javac` + JUnit + PIT** — push のたびに GitHub Actions が Temurin 21 でコンパイル＆全テスト＆変異解析（バッジ参照）。
4. **コンパイル時の網羅性検査** — `ListItem` が `sealed` なので、`switch` の分岐漏れは
   実行時ではなく**コンパイルエラー**になる（→ [`docs/04-compile-safety.md`](docs/04-compile-safety.md) に javac ログ）。

```
$ ./gradlew test pitest
BUILD SUCCESSFUL
315 tests, 0 failures        # 特性化 307 入力 + ユニット 8
mutation: 22/22 killed (100%), test strength 100%
```

## 🔗 ブラウザデモ（非エンジニア向けの補助）

GitHub Pages：**https://ktamura-art.github.io/java-refactoring-demo/**

課題カードのハイライト、before/after 出力の一致判定、工程の可視化。
※ ページ内の実行はブラウザ上の再現であり、**実JVMの保証は上記 CI / 特性化テスト**が担う。

- 🧬 **PITミューテーションレポート（HTML）**：https://ktamura-art.github.io/java-refactoring-demo/demo/pitest/index.html
  （変異が殺された行の色分けを直接確認できる。`./gradlew pitest` の出力スナップショット）

## 題材と課題

「公式ショップ一覧」画面。カテゴリ見出しとショップ項目を並べ、検索・並び替えを行う。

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
  04-compile-safety.md    型による網羅性検査の実証（javacログ）
  05-mutation-testing.md  PITでテストの実効性を証明（100%）
before/…/ShopListScreen.java            レガシー実装
after/…/                                 リファクタ後
  model/  ListItem / ScreenUiState / SortType
  data/   Shop / ShopDao / ShopRepository
  ui/     RowRenderer
  ShopListViewModel.java
  test/   ShopListViewModelTest.java      (JUnit 5・ユニット)
verification/…/BehaviorEquivalenceTest.java  旧↔新の特性化テスト
demo/index.html           ブラウザ比較デモ
```

## ビルド & テスト

Java 21 以上（`switch` パターンマッチ・`record`・`sealed`）。

```bash
./gradlew test          # コンパイル + JUnit + 特性化テスト
./gradlew pitest        # ミューテーションテスト（PIT・閾値100%）
```

レポート：`build/reports/tests/test/index.html`（テスト）、`build/reports/pitest/index.html`（変異解析）。

## ライセンス

MIT
