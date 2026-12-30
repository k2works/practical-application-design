---
type: Plan
title: "Bolt 36-4 ステップ計画 - 薄いテストの補強"
description: "複製、区分の絞り込み、差し戻し・取り下げ、承認の同時実行のテストを足す。"
tags: [plan, bolt]
status: stable
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-6.md
    title: "IT6 の計画"
---

# Bolt 36-4 ステップ計画 - 薄いテストの補強

## ステップ

- [x] 1. 締めた月の決算整理の複製と、区分の絞り込みのテストを足す
- [x] 2. 差し戻し・取り下げと、承認の同時実行のテストを、H2 と PostgreSQL の両方で流す

いずれも、できている動きを確かめるテストです。実装は変えていないため、先に失敗させてはいません。
