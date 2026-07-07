# 商談デモ台本（エンジニア相手）

狙い：**「AIリファクタは"良くなる"だけでなく、"壊れない・検証まで回る"」**を、
スライドではなく**動くもの**で信じさせる。所要 10〜15分。

前提ツール：JDK 21＋このリポジトリ（`./gradlew test pitest` が通る状態）。
※ ネットや端末が使えない場面用に「ノーセットアップ版（画面共有だけ）」も用意。

---

## トラックA：ノーセットアップ版（画面共有のみ・5分）

相手の環境に何も入れずに、公開物だけで一周する。

1. **README の緑バッジ** → クリックして **Actions の生ログ**を見せる
   → *「スライドじゃなく、実際に GitHub 上で javac＋JUnit＋PIT が回って緑です」*
2. **デモサイト** https://ktamura-art.github.io/java-refactoring-demo/
   - 検索欄に `cafe` `RUN` と打つ → 左右（旧 `renderRow` / 新 `RowRenderer`）が**毎回一致**
   → *「作り直しても、利用者から見た挙動は1文字も変わらない」*
3. **PITレポート**（デモ内のボタン→）を開く
   → *「カバレッジは"通ったか"だけ。PITは"バグを注入して殺せるか"。全行グリーン＝test strength 100%」*
4. **docs/** の設計書を見せる → *「一発芸じゃない。設計→タスク→実装が文書で残る」*

---

## トラックB：ライブ端末版（本命・10分）

**「壊してみせる」**のが山場。安全網が赤くなる瞬間を目の前で作る。

### 0. 準備（事前に済ませておく）
```bash
git clone https://github.com/ktamura-art/java-refactoring-demo
cd java-refactoring-demo
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # JDK 21
./gradlew test pitest          # 一度通しておく（緑を確認）
```

### 1. まず緑を見せる（30秒）
```bash
./gradlew test pitest
# → 315 tests, 0 failures / mutation 22/22 (100%) / BUILD SUCCESSFUL
```
*「これが出発点。全部緑。ではここから、わざと壊します」*

### 2. 実演①：挙動を1行だけ改悪 → 特性化テストが即検知
`after/src/main/java/shop/ShopListViewModel.java` の `matchesSearch` で
`.contains(...)` を `.startsWith(...)` に変える（部分一致→前方一致の"仕様バグ"）。
```bash
./gradlew test
# → BehaviorEquivalenceTest が search="o" 等で大量 FAILED
```
*「旧実装と挙動がズレた瞬間、約300入力の特性化テストが検知して落ちる。人の目視ではなく機械が」*
→ **元に戻す**（`git checkout .`）。

### 3. 実演②：switch のケースを消す → コンパイルが通らない
`after/src/main/java/shop/ui/RowRenderer.java` の `case ListItem.Item ...` を削除。
```bash
./gradlew compileJava
# → エラー: switch式がすべての可能な入力値をカバーしていません
```
*「見出し／アイテムの処理漏れは実行時じゃなく"コンパイル時"に落ちる。sealed の網羅性検査」*
→ **元に戻す**。

### 4. 実演③：テストを1つ消す → PITが「守れてない」と赤にする
`after/src/test/java/shop/ShopListViewModelTest.java` の
`search_null_isTreatedAsEmpty()` テストを丸ごと削除。
```bash
./gradlew pitest
# → Generated 22 mutations Killed 21 (95%) / Test strength 95% / BUILD FAILED
```
*「テストを弱めると、殺せない変異が残り、閾値100%で CI が落ちる。"テストを甘くしたらマージできない"仕組み」*
→ **元に戻す**。

### 5. 締め
```bash
git checkout . && ./gradlew test pitest   # 再び全部緑
```
*「壊せば必ずどこかが赤くなる。この安全網があるから、AIでレガシーを作り直しても怖くない」*

---

## よく来る質問への即答

| 質問 | 返し |
|------|------|
| 「デモ用の作り込みでは？」 | 特性化テストは旧クラスを**実際にnewして**動かし比較。ソースを見せる（`verification/…/BehaviorEquivalenceTest.java`）。 |
| 「うちの巨大コードでも回る？」 | 対象を1クラス切り出し、同じ4点（特性化・JUnit・PIT・CI）を貼るだけ。工程は `docs/` の通り。 |
| 「PITの100%は盛ってない？」 | `STRONGER` セット・閾値100%で CI ゲート。落ちるところを今お見せした通り。 |
| 「Java 17でも動く？」 | record/sealed は17+。switchパターンは21+。`--release` で言語レベルを固定。 |

---

## チートシート（コピペ用）

```bash
# 緑確認
./gradlew test pitest

# 実演① 挙動改悪（contains→startsWith）してから
./gradlew test        # 特性化テストが赤

# 実演② RowRenderer の case を消してから
./gradlew compileJava # コンパイルエラー

# 実演③ 任意のテストを消してから
./gradlew pitest      # 変異生存で赤(<100%)

# 復旧
git checkout .
```
