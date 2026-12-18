---
type: Report
title: "IT18 コードレビュー - 使い始めの日の表示と返済"
description: "IT18（Bolt 75-1〜78-1）の 5 視点（プログラマー・テスター・アーキテクト・テクニカルライター・ユーザー代表）のレビューの統合結果と、対応の方針。"
tags: [review, it18]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-18T11:39:26Z }
sources:
  - id: iteration-plan-18
    resource: /development/iteration_plan-18.md
    title: "IT18 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-18T11:51:43Z }
---

# IT18 コードレビュー

## レビュー対象

コミット範囲 `f8e84a99..a2f1665a`（Bolt 75-1〜78-1）の `apps/sales-management` と `docs/`。

## 総合評価

高の指摘はありません。層の向き、1 取引の読み、外部結合に差し替えた SQL の数え方は、問題がないと確かめられました。重い指摘は、テストが捕まえられない抜け（`DISTINCT`、開始日の PostgreSQL での読み）、開始日の前提がコメントだけで守られていたこと、運用の手順が実行できないことです。これらは直しました。画面の文と並びを変える提案は、下の「人の判断」に残します。

## 対応したもの

| # | 指摘（重要度） | 指摘元 | 対応 |
| :--- | :--- | :--- | :--- |
| 1 | 外部結合の `DISTINCT` を消しても緑（中） | tester | 期間の前に 2 回、期間に 2 回の例を H2 と PostgreSQL に足した。外すと失敗することを確かめた |
| 2 | 「紐づけ済みがいれば開始日がある」がコメントだけ（中） | programmer、architect | `顧客の購入状況` の生成で確かめる（テストを先に書いて赤を確かめた） |
| 3 | 開始日の読みが PostgreSQL で未実行（中） | tester | `postgresTest` に例を足した |
| 4 | 紐づけ済み 0 人のとき行を出さない条件が、単体で固定されていない（中） | tester | 開始日がある状況でのテストにした |
| 5 | 運用の手順が、行数の使い道、記録先、実行時間の知り方を欠く（中 3） | technical-writer、architect | 見込みの行数と記録の表を足し、実行時間の基準を外して表示時間 1 つにした。確かめる月を書いた |
| 6 | 画面案に、差し替え前の `NOT EXISTS` が残る（中） | architect | 数え方だけを書き、問い合わせの形はデータモデルへのリンクにした |
| 7 | 性能の目安の根拠が、再現できない値（中） | architect | `data-model.md` 9 章に、根拠にしないことと、画面 1 回分は未測定であることを書いた |
| 8 | 低：テストの仕込みと境界値の表の不一致、キャプチャの日付が開始日と重なりうる、マニュアルの表の並びと字下げと日付の例、SQL のコメント、`@Transactional` の注意、空行 | 各 | 直した |

## 持ち越し

| 指摘 | 指摘元 | 行き先 |
| :--- | :--- | :--- |
| 画面 1 回分（6 本の読み）の表示時間を、繰り返し実行できる形で測る | architect | 次の IT |
| 12 月のキャプチャに、大口の注文が並ぶ様子が出ない | technical-writer | 次にキャプチャを直すとき |
| 応答のテストに、状況の組み立ての重複が残る | programmer | 引数を次に変えるとき |
| 前の期間との差、同じ日の 2 回の数え方 | user-representative | Q45・Q46 の返事のあと |

## 人の判断

画面の文と並びを変える提案です。承認した文なので、変えていません。

| # | 提案 | 指摘元 |
| :--- | :--- | :--- |
| P1 | 記録の開始日から 1 年未満のときは、歳暮の一言の「前の年の 12 月」を言わない（記録がないのに案内している） | user-representative |
| P2 | 「その日に近い期間」が何か月かを書く（専務への確認が要る） | user-representative |
| P3 | 表の並びの説明（購入金額の大きい順…）を、表の上に移す | user-representative |
| P4 | 未紐づけが 0 件でも「0 件・0 円」と出す | user-representative |
| P5 | 「初めて購入」の説明を短くし、開始日の文を先頭にする | user-representative |

## ゲートの結果

レビューの修正後に、`check`・`postgresTest`・`e2eTest`・`manualCapture`・`guidedTour` が成功し、SonarQube の Quality Gate が PASS。
