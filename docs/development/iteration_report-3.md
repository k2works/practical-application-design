---
type: Report
title: "IT3 完了報告書 - 商品・顧客"
description: "IT3 の達成状況、品質の指標、レビューの結果、残っている課題。"
tags: [report, iteration]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-15T10:44:25Z }
sources:
  - id: iteration-plan-3
    resource: /development/iteration_plan-3.md
    title: "IT3 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-15T10:49:28Z }
---

# IT3 完了報告書

## 要約

価格を設定して商品を探せ、顧客を登録して特定できる状態になりました。Bolt 23-1 から 29-1 の 12 件がすべて完了し、デモ項目の 3 シナリオ（価格の変更、顧客の特定と重複の候補、販売終了）が自動で通ります。承認は IT3 の最後にまとめて受けます（未承認）。

## 達成状況

| ユーザーストーリー | 状態 | 備考 |
| :--- | :--- | :--- |
| US-02 価格の設定 | 完了 | 適用期間、重なりの拒否（PostgreSQL の排他制約）、変更履歴と監査 |
| US-03 商品の更新・販売終了 | 完了 | 物理削除の入口をなくした。販売終了日の翌日から店頭に出ない |
| US-04 店頭の商品検索 | 完了 | 区分、名称・読み、よく売れる順（ADR-015） |
| US-07 顧客の登録 | 完了 | 識別キー、同一人物の候補、採番、監査 |
| US-08 顧客の特定 | 一部 | 検索と候補の表示は完了。販売への引き継ぎは US-13 で対応 |
| US-09 履歴の照会 | 一部 | 購買履歴は完了。提案履歴は US-16、ギフト送付先は US-10、取消の表示は US-14 で対応 |

## 品質の指標

| 項目 | 値 |
| :--- | :--- |
| ゲート（check、e2eTest、postgresTest、guidedTour） | 成功 |
| SonarQube の Quality Gate | PASS（Bug 0、Vulnerability 0、Code Smell 0、重複 0%、カバレッジ 97.1%） |
| OKF の検査 | ERROR 0、WARN 16 |
| スキーマの変更 | 価格の排他制約、商品の物理削除の禁止（表のコメント） |

## レビューの結果

[IT3 コードレビュー](../review/sales-management_it3_review_20261215.md)を参照。重大な欠陥はなく、高優先度の 2 件（PostgreSQL のテスト、ADR の追記）に対応しました。残した指摘は 15 件で、IT4 に引き継ぎます。

## 追加の変更

- 開発環境とデモ環境のログイン画面で、`senmu` と `staff` を選べるようにした。デモに配備済み（`c63c32ed`）。

## ユーザーマニュアル

画面を増やしましたが、`docs/manual` は未作成です。新規作成の承認を受けてから書きます（[ふりかえり](retrospective-3.md)の人の判断 2）。

## 課題と残作業

[ふりかえり](retrospective-3.md)の「IT4 への引き継ぎ」を参照。

## GitHub

Issue のクローズと Project の更新は、承認を受けてから行います。
