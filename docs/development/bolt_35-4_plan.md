---
type: Plan
title: "Bolt 35-4 ステップ計画 - 締めた後の期首残高の訂正"
description: "最初の月を締めた後は、期首残高の仕訳を訂正で直せるようにする（IT6 の決めること 3）。"
tags: [plan, bolt]
status: stable
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-6.md
    title: "IT6 の計画"
---

# Bolt 35-4 ステップ計画 - 締めた後の期首残高の訂正

## ステップ

- [x] 1. 締めた後に訂正できるテストを書き、失敗を確認する
- [x] 2. 訂正を断る理由に、期間を締め終えたかを足す

## 決めたこと

| 項目 | 内容 |
| :--- | :--- |
| 直し方 | 赤伝と黒伝を、締めていない期間に記帳する（[データモデル](../design/data-model.md) 5.5.4） |
| 締め申請中 | 訂正できない。取り下げるか差し戻して、登録し直す |
| 限界 | 期首残高の明細が 200 行を超えると、黒伝は画面の上限（200 行）で入力できない。赤伝だけの訂正はできる |
