---
type: Plan
title: "Bolt 33-2 ステップ計画 - 締めた月への記帳を断ることの確認"
description: "締めた月の残高が、下書き・訂正・期首残高の登録し直しで変わらないことを通しで確かめる。"
tags: [plan, bolt]
status: stable
generated: { by: process:claude-code, at: 2026-12-30T11:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-5.md
    title: "IT5 の計画"
---

# Bolt 33-2 ステップ計画 - 締めた月への記帳を断ることの確認

## ゴール

社長が承認した月の残高は、後からのどの操作でも変わらない（US-18、IT4 の持ち越し）。

## ステップ

- [x] 1. 締めの承認の後に、下書きの保存、訂正、期首残高の登録し直しを試す通しのテストを、H2 と PostgreSQL で足す

## 結果

本体は直していない。IT4 と Bolt 32・33 で入れた期間の状態の確認で、3 つの操作はどれも断られた。そのため、テストは足した時点で成功した（失敗の確認はできていない）。次の月の日付の訂正はでき、締めた月の残高は変わらない。
