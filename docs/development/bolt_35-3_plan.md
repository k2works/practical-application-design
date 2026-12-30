---
type: Plan
title: "Bolt 35-3 ステップ計画 - 財務諸表の印刷を監査ログに残す"
description: "印刷のボタンで監査ログに残してから、印刷を開く（IT6 の決めること 2）。"
tags: [plan, bolt]
status: stable
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-6.md
    title: "IT6 の計画"
---

# Bolt 35-3 ステップ計画 - 財務諸表の印刷を監査ログに残す

## ステップ

- [x] 1. 印刷で監査ログに残るテストを書き、失敗を確認する
- [x] 2. 記録の入口を足し、記録できたときだけ印刷を開く

## 決めたこと

| 項目 | 内容 |
| :--- | :--- |
| 記録する範囲 | 画面の「印刷する」ボタン。ブラウザのメニューからの印刷は、アプリでは分からないので記録しない |
