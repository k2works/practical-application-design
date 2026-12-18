---
type: Plan
title: "Bolt 67-1 ステップ計画 - テスト基盤と規約の返済（M8）"
description: "IT15 の Bolt 67-1。テスト共通の上限設定を、Gradle を通さない実行でも効く形にし（IDE での実行は未確認）、移行のコールバックは冪等に書く規約を書き、画面案の「前日比」を直す。実装の途中で、IT14 の H1 の修正が空振りしていたことが分かり、直した。"
tags: [plan, bolt]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-18T02:12:15Z }
sources:
  - id: iteration-plan-15
    resource: /development/iteration_plan-15.md
    title: "IT15 Bolt 計画"
  - id: review-14
    resource: /review/sales-management_it14_review_20261218.md
    title: "IT14 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-18T01:31:16Z }
---

# Bolt 67-1 ステップ計画 - テスト基盤と規約の返済

## ゴール

テスト共通の設定が、Gradle を通さない実行（IDE のネイティブ実行）でも同じに効く（IT14 M8）。移行のコールバックの規約と、画面案の食い違いを直す。

## 調べて分かったこと

| 事実 | 出典 | 計画への影響 |
| :--- | :--- | :--- |
| 宛名一覧の上限 100000 は、`build.gradle.kts` の `systemProperty` だけで効いていた。IDE のネイティブ実行では効かず、既定の 500 になる | `build.gradle.kts` | テストの資源（`src/test/resources/config/application.properties`）に移す。`config/` は、本体の `application.yaml` を隠さず、足される |
| `postgresTest`・`e2eTest`・`manualCapture` も、テストの実行時クラスパスを共有している | `build.gradle.kts` | 1 か所に置けば、全部に効く |
| 画面案の salt 図が、日の比べ方を「前日比」としている。実装は「前週比」（日と週は前週と比べる） | `ui_design.md`、`集計期間` | 画面案を実装に合わせる |
| 移行の流し直しは、`afterMigrate` も再び実行する。冪等に書く規約が手順書にない | IT14 レビュー | `data-model.md` の 7.6 に書く |

## ステップ

- [x] 1. 赤：`テストの共通設定Test`（Spring の設定を、Gradle を通さずに読む）を書く。`build.gradle.kts` の `systemProperty` を外して、失敗を確認する
- [x] 2. 緑：`src/test/resources/config/application.properties` に上限を置く。全体の単体テストが緑であることを確かめる
- [x] 3. 規約：`data-model.md` 7.6 に、コールバックは冪等、の規約を書く
- [x] 4. 画面案：salt 図の「前日比」を「前週比」に直す
- [x] 5. `check`・`postgresTest`・`e2eTest` を通し、結果を記入してコミットする

### 落とす順

IT15 の計画どおり、遅れたときの最初の落とし先は M8 でした。実際には小さく済んだので、落とさなかった。

## 結果

- 2026-12-18 完了。テスト共通の上限（`sales.proposal.list-limit=100000`）を、`build.gradle.kts` から、テストの資源 `src/test/resources/config/application.properties` に移した。`テストの共通設定Test`（IT16 で `proposal.application` から `testsupport` に移し、`dev` プロファイルで読む形にした）が、Gradle を通さずに値を読んで確かめる。赤は、`systemProperty` を外した状態で確かめた。IDE のネイティブ実行そのものは、ここでは動かせていない（Spring の設定の読み込みを使うテストで、同じ条件を作って確かめた）
- 規約：`data-model.md` 7.6 に「コールバックは冪等」を足した。画面案の salt 図の「前日比」を「前週比」に直した
- **IT14 の H1 の修正が、空振りしていた。** `SalesDatabase.migrate` の `.outOfOrder(true)` が、改行の文字（`\n`）のまま、コメントの行に入っていて、実際には効いていなかった。レビューの記録は「修正済み」だったが、実際は未修正だった。正しい改行に直した（次の移行を足しても、履歴から 1 行を消して流し直すテストが通る）。同じ壊れ方（行末の `\n` の文字）が、ほかのソースにないことを検索で確かめた
- 計画との差：計画書を、実装を始めたあとに書いた（Bolt 66-1・66-2 は先に書いた。T65 に反する）。理由は、M8 が小さく、調べながら進めたため。次からは、小さくても先に書く
- 計画との差（追記）：IT15 計画の完了の確認「IDE のネイティブ実行でも、案内のテストが通る」は、この環境では IDE を動かせないため、満たしていない（Gradle を通さない設定の読み込みで、同じ条件を作って確かめた）。人が IDE で 1 度流して確かめる（IT15 のクローズの確認事項に入れた）
- 確認：`check`（`ArchitectureTest`・静的解析を含む）・`postgresTest`・`e2eTest` が、2 分 41 秒で緑
