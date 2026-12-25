---
type: Plan
title: "Bolt 101-1 計画 - 商品企画のドメイン（productplan コンテキスト）"
description: "US-27 の土台。商品企画の集約、状態の遷移、試作の記録、採否の規則を、単体テストで作る。新しいコンテキスト productplan の置き場と依存の向きを ADR-022（draft）に書き、ArchUnit の表に足す。"
tags: [plan, bolt, it26, productplan, domain]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-25T06:22:30Z }
sources:
  - id: iteration-plan-26
    resource: /development/iteration_plan-26.md
    title: "IT26 Bolt 計画（Bolt 101-1、E13）"
---

# Bolt 101-1 計画 - 商品企画のドメイン

IT26 の計画のタスク 2.x の最初（US-27）。DB・画面は、Bolt 101-2 以降。

## 誰が・いつ・何を探すか（T109）

- 専務が、企画を起こし、試作の結果と店舗の評価を見て、採用か見送りかを決める。見送った理由は、次の企画で探す。
- 職人・工場の担当者が、試作の結果（メモ・原価見込み）を残す。

## 設計の要点

- 置き場は、新しいコンテキスト `productplan`（ADR-022、draft）。`product` に置くと、`stock → product`（既存）と循環する。
- 状態：企画中 → 試作評価 → 採用 → 商品登録済 → 販売中。企画中・試作評価からは、見送りにもできる。見送りと販売中は、終わりの状態。
- 規則：試作は、企画中・試作評価のときだけ記録できる。採用は、試作評価のときだけ。採用と見送りは、理由が要る。商品登録済は採用のあと、販売中は商品登録済のあと。
- 企画は不変の値（record）で、操作は新しい値を返す。

## ステップ

- [x] 1. 失敗する単体テスト（状態の遷移、試作の記録、採否と理由）
- [x] 2. ドメイン：企画番号・企画の状態・試作の記録・商品企画
- [x] 3. ArchUnit の「許す向き」に productplan を足す（product・stock・sales・proposal）
- [x] 4. ADR-022 を draft で書く（承認は IT26 の終わりにまとめて）
- [x] 5. `check` を流す（`checkstyle`・`pmd`・`spotbugs`・単体テスト・ArchUnit）
