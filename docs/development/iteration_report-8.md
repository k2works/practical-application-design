---
type: Report
title: "IT8 完了報告書 - 同時送信の仕上げと導入の準備"
description: "IT8 の達成状況、品質の指標、レビューの結果、残っている課題。"
tags: [report, iteration]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-16T14:30:30Z }
sources:
  - id: iteration-plan-8
    resource: /development/iteration_plan-8.md
    title: "IT8 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-16T21:44:02Z }
---

# IT8 完了報告書 - 同時送信の仕上げと導入の準備

## エグゼクティブサマリー

IT7 の持ち越し（追記の同時送信、集計の分離レベル、後入力の顧客の確認、控え番号の列）を返しました。導入の準備は、実機の確認・件数の見積もり・訓練の手順として用意しました。**実施は人の作業**として残っています。新しいストーリーはありません。スキーマの変更もありません。

## 達成状況

| Bolt | 内容 | 状態 |
| :--- | :--- | :--- |
| 48-1 | 同じ追記要求の同時送信を、両方成功にする（`ON CONFLICT DO NOTHING`、0 行の判定、監査は追記したときだけ） | 完了。CI の不安定さを 1 件直した |
| 48-2 | 集計の分離レベルを PostgreSQL で確かめる、CSV の日時の書式、取消日時の半開区間、税込の式の部品化 | 完了 |
| 49-1 | 後入力の「顧客を確かめる」（Q19）、販売ごとの CSV の控え番号の列（Q20） | 完了 |
| 49-2 | 前週比の文、販売ごとの CSV の E2E、マニュアルの追記 | 完了 |
| 50-1 | 導入の準備（実機の確認の手順、12 月の件数の見積もり、訓練の準備状況） | 手順と見積もりは完了。実施は人 |

## 品質の指標

| 指標 | 値 |
| :--- | :--- |
| `./gradlew check e2eTest postgresTest guidedTour` | BUILD SUCCESSFUL（レビュー修正の後） |
| SonarQube Quality Gate | PASS |
| OKF | ERROR 0 / WARN 16 |
| CI（Sales Management CI） | `4fb882b6` まで success。レビュー修正のコミットは push 後に確認する |

## レビューの結果

5 視点のレビューを実施しました（[IT8 コードレビュー](../review/sales-management_it8_review_20261217.md)）。クローズ前に 12 件を直し、11 件を持ち越しました。専務の判断が要るのは Q21〜Q23 です。

## 課題と残作業

- 実機の確認（Bolt 40-2、50-1 の A）。復旧訓練・紙運用の訓練（ステージング環境が先）。ADR-016 の選択。
- レビューの持ち越し（C〜K）。

## 次のイテレーションへの引き継ぎ

[ふりかえり](retrospective-8.md) の「IT9 への引き継ぎ」を参照。

## マニュアルの更新

7・8・9 章と付録 B を直し、運用要件 6.4 と UI 設計 6.6a・6.10 を合わせました。キャプチャは `manualCapture` で再生成しました。
