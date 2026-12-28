---
type: Plan
title: "Bolt 112-2 計画 - 顧客の購買履歴に EC の購買を出す（名寄せをたどる）"
description: "顧客の詳細（S-04）の購買履歴に、名寄せで結んだ EC 注文の出荷済の購買を出す。解除したら別の人の履歴から外れる。EC の売上に顧客番号は書かない（G5）。"
tags: [plan, bolt, it28, ecorder, customer]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-27T02:11:50Z }
sources:
  - id: iteration-plan-28
    resource: /development/iteration_plan-28.md
    title: "IT28 計画"
verified:
  - { by: human:k2works, at: 2026-12-28T00:26:49Z }
---

# Bolt 112-2 計画

## 決めたこと（G5・決定 2）

- 顧客の購買履歴に、その顧客に**いま統合している**（名寄せの最後の行が統合）EC 注文のうち、**出荷済**のものを出す。出荷日・自社の商品名・数量・金額（税込の行合計）。店頭販売の履歴と、日付の新しい順に混ぜる
- 解除したら、その注文は履歴から外れる。EC の売上には顧客番号を書かないので、売上の記録は書き換えない
- 窓口は shared の「EC 購買履歴の照会」。顧客は ecorder を知らず、ecorder が実装する（ADR-015 と同じ形）
- 「初回」の判定は、EC の購買が 1 件でもあれば、初回でないにする
- 表・認可の変更なし

## ステップ

- [x] 計画を書く（この文書）
- [x] EC購買履歴の確認Test（赤）→ 窓口・実装
- [x] 顧客の詳細の照会で混ぜる・画面のテスト
- [x] E2E は 20 章の流れに含めない（画面のテストで確かめる）。マニュアル（顧客の章）に 1 行
- [x] ゲートが緑（単体 2,249・PostgreSQL 212・E2E 102、静的解析）、コミット
