---
type: Plan
title: "Bolt 40-4 ステップ計画 - 帳簿の印刷の監査"
description: "元帳と試算表の印刷を監査ログに残し、会計期間にない月の印刷の記録を断る。"
tags: [plan, bolt]
status: draft
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-7.md
    title: "IT7 の計画"
---

# Bolt 40-4 ステップ計画 - 帳簿の印刷の監査

IT7 の決めること 4 の案 A です（NFR-S-23）。

- [x] 試算表と総勘定元帳の印刷ボタンは、監査ログに残せたときだけ印刷を開く
- [x] 記録の形は CSV 出力と同じ（帳票と指定）
- [x] 財務諸表の印刷の記録は、会計期間にない月の末日を断る
- [x] 役割の制限のテストに 2 つの操作を足す

ブラウザの印刷のメニューから直接印刷した場合は、記録に残りません。
