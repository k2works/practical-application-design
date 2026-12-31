---
type: Plan
title: "Bolt 40-2 ステップ計画 - 期首残高がない最初の月の締め"
description: "期首残高が未登録の最初の月は、警告を示し、承知したときだけ締めを申請できる。"
tags: [plan, bolt]
status: draft
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-7.md
    title: "IT7 の計画"
---

# Bolt 40-2 ステップ計画 - 期首残高がない最初の月の締め

IT7 の決めること 3 の案 A です。

- [x] 最初の会計期間で、有効な期首残高の仕訳がないときは、締めの条件に「承知が要る」を持つ
- [x] 申請の画面に警告、期首残高の画面へのリンク、確認のチェックを出す
- [x] チェックがない申請は、サーバーでも断る
- [x] マニュアル（月次締め）

承認の時には確かめません。申請の後は、締め申請中で期首残高を登録できないためです。
