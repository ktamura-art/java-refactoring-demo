# 録画デモ 絵コンテ・台本（非同期送付用）

狙い：無音・流し見でも「壊すと必ず赤くなる安全網」が伝わること。目標尺 **4分**。
撮影：画面録画（QuickTime/Loom）、ターミナルは**フォント20pt以上**、1080p。
編集：gradle のビルド待ちは**カット**して詰める。各カットに**テロップ**必須。

---

## カット割り（尺の目安）

| # | 尺 | 画面 | テロップ（大） | ナレーション/字幕 | 実行コマンド |
|---|----|------|----------------|-------------------|--------------|
| 0 | 0:00–0:15 | タイトル → GitHubのREADME緑バッジ | **「壊れずに作り直せる」を実証** | 「レガシーJavaのリファクタが安全に回ることを、動くもので示します」 | — |
| 1 | 0:15–0:35 | Actions の成功ログ（javac+JUnit+PIT） | **本物のCIが緑** | 「スライドではなく、GitHub上で実際にコンパイル・テスト・変異解析が緑です」 | （ブラウザ） |
| 2 | 0:35–1:15 | デモサイトで検索欄に `cafe`→`RUN` | **旧実装＝新実装（出力一致）** | 「作り直しても、利用者から見た挙動は1文字も変わりません」 | （ブラウザ） |
| 3 | 1:15–1:35 | ターミナル：緑の出発点 | **まず全部グリーン** | 「315テスト・変異22/22。ここからわざと壊します」 | `./gradlew test pitest` |
| 4 | 1:35–2:20 | ①`contains`→`startsWith`に改悪→実行 | **実演①：挙動を1行改悪 → 特性化テストが赤** | 「旧と挙動がズレた瞬間、約300入力の特性化テストが検知」 | `./gradlew test` |
| 5 | 2:20–2:55 | ②`RowRenderer`のcase削除→コンパイル | **実演②：型の網羅漏れ → コンパイルエラー** | 「処理漏れは実行時でなくコンパイル時に落ちる（sealed）」 | `./gradlew compileJava` |
| 6 | 2:55–3:35 | ③`onSearch(null)`テスト削除→PIT | **実演③：テストを弱める → PITが赤(95%)** | 「テストを甘くすると変異が生き残り、100%ゲートでCIが落ちる」 | `./gradlew pitest` |
| 7 | 3:35–3:50 | `git checkout .`→再実行で緑 | **壊せば必ず赤・直せば緑** | 「この安全網があるから、AIでレガシーを作り直しても怖くない」 | `git checkout . && ./gradlew test pitest` |
| 8 | 3:50–4:00 | 締めスライド（URL/連絡先） | **リポジトリ・CI・PITレポート公開中** | 「詳細は概要欄のリンクから」 | — |

---

## テロップ原則
- 1カット1メッセージ。**赤い文字＝壊れた／緑＝安全**で統一。
- コマンドを打つ瞬間は画面下部にコマンドを大きく表示。
- FAILED / エラー行が出たら**赤い枠**で強調（編集で囲む）。

## 説明欄テンプレ（Loom/YouTube概要）
```
レガシーJavaを「壊さずに」リファクタリングする実証デモ（4分）
00:00 概要 / 00:15 CIが緑 / 00:35 挙動の等価 / 01:35 壊す実演①②③ / 03:35 まとめ

▸ リポジトリ: https://github.com/ktamura-art/java-refactoring-demo
▸ CI(緑ログ): https://github.com/ktamura-art/java-refactoring-demo/actions
▸ PITレポート: https://ktamura-art.github.io/java-refactoring-demo/demo/pitest/index.html
▸ 手法(Doc-First): docs/ 配下の設計書
```

## 事前準備（撮影前に1回）
```bash
git clone https://github.com/ktamura-art/java-refactoring-demo && cd $_
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
./gradlew test pitest   # 緑を確認・依存DLを済ませておく（本番の待ち時間短縮）
```

## GIF 化（提案書・READMEに貼る用）
実演①と③の「赤くなる瞬間」だけを 6〜10秒の GIF に。
```bash
# 例: macOSなら Kap や gifski で mp4 → gif
```
