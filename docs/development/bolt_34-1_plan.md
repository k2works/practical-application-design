---
type: Plan
title: "Bolt 34-1 ステップ計画 - 財務諸表の印刷用の表示"
description: "貸借対照表と損益計算書を、ブラウザの印刷で紙や PDF にできるようにする。"
tags: [plan, bolt]
status: stable
generated: { by: process:claude-code, at: 2026-12-30T12:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-5.md
    title: "IT5 の計画"
---

# Bolt 34-1 ステップ計画 - 財務諸表の印刷用の表示

## ゴール

財務諸表（S-08）を印刷すると、会社名、単位、対象の日付、表だけが出る。PDF は印刷の画面で保存する（US-19・US-20、IT5 の決めること 5）。

## ステップ

- [x] 1. 印刷用の見出しとボタンのテストを書き、失敗を確認する
- [x] 2. 会社名と単位、印刷のボタンを足し、印刷では入力欄とボタンを隠す

## 決めたこと

総勘定元帳へのリンクは、Bolt 31-2・31-3 で入れてあるので、この Bolt では足さない。
