---
type: Plan
title: "Bolt 93-2 計画 - 引当の表と保管庫、同時の引当"
description: "入出庫履歴にロット内連番と引当の区分を足し、引当・引当明細の表と保管庫を作る。同時の引当で残数を超えないことを PostgreSQL で確かめる。"
tags: [plan, bolt, it24]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-24T09:30:19Z }
sources:
  - id: iteration-plan-24
    resource: /development/iteration_plan-24.md
    title: "IT24 Bolt 計画"
  - id: adr-019
    resource: /adr/019-concurrent-allocation-uses-lot-sequence-unique-constraint.md
    title: "ADR-019 同時の引当の排他制御（案）"
verified:
  - { by: human:k2works, at: 2026-12-24T11:31:26Z }
---

# Bolt 93-2 計画 - 引当の表と保管庫

スキーマの変更は、確認必須の操作です。IT24 の「承認は最後にまとめて実施する」に従い、移行は案として書いて検証し、人の確認は IT24 の終わりに受けます。

## ゴール

引当・出庫・取消が、追記だけの履歴として保存でき、同時の引当で残数を超えない（ADR-019）。

## ステップ

- [x] 1. 失敗する PostgreSQL のテスト：候補（残数）、引当の記録、出庫、取消、状態の復元、権限（UPDATE・DELETE 不可）、同時の引当
- [x] 2. 移行：履歴の区分の CHECK を外す（H2 と PostgreSQL で別）、連番・引当 ID の列、新しい CHECK、引当データ・引当明細データ、採番 `ALLOC`
- [x] 3. 保管庫：`引当リポジトリ`（domain）、`引当データソース`・`引当Mapper`（datasource）。残数の確認と連番の採りを 1 つの SQL の文で行う
- [x] 4. 入荷入庫の記録に、連番 1 を入れる（既存の経路の追従）
- [x] 5. 全体の `check` と `postgresTest`

## 結果

入出庫履歴にロット内連番と引当 ID を足し、移動区分の CHECK を、H2 と PostgreSQL の別の移行で外してから名前付きで足し直した。引当データ・引当明細データ（追記のみ）と採番 `ALLOC` を足した。保管庫は、残数の確認と連番の採りを 1 つの SQL の文で行う。PostgreSQL のテスト 6 件（候補、引当、ロットをまたぐ、出庫と取消の復元、権限、同時の引当）が通り、同時の引当は 1 件だけ成功し、負けた側は `同時の更新` になった。採番の行ロックが引当を直列にすることが分かり、ADR-019 に書き足した。`check` と `postgresTest` が成功した。
