---
type: ADR
title: "ADR-022: 商品企画は、新しいコンテキスト productplan に置く"
description: "商品企画（US-27〜29）の置き場を、product ではなく新しいコンテキスト productplan にする理由と、依存の向きを書く。product に置く案と、stock に置く案を却下した理由も残す。承認待ち（draft）。"
tags: [adr, architecture, context, productplan]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-25T06:22:30Z }
sources:
  - id: iteration-plan-26
    resource: /development/iteration_plan-26.md
    title: "IT26 計画（決定 E13）"
  - id: bolt-101-1-plan
    resource: /development/bolt_101-1_plan.md
    title: "Bolt 101-1 計画"
  - id: adr-015
    resource: /adr/index.md
    title: "ADR-015（コンテキストの依存の向き）"
---

# ADR-022: 商品企画は、新しいコンテキスト productplan に置く

日付: 2026-12-25

## ステータス

提案（draft）。IT26 の終わりに、まとめて承認を求める。実装は Bolt 101-1 から始めてある。

## 文脈

IT26 で、商品開発支援（US-27 商品企画、US-28 企画から商品へ、US-29 販売反応）を作る。商品企画は、冷凍在庫のロット（`stock`）を企画に紐づけ、採用した企画を商品（`product`）として登録し、販売実績（`sales`）と提案の反応（`proposal`）を読む。

依存の向きは、ADR-015 の表で決めたものだけを許している（`retail → product, sales`、`proposal → product`、`stock → product`）。

## 決定

**新しいコンテキスト `productplan`（商品開発）を作る。**

- 置く：商品企画、試作の記録、採否、企画と商品・ロットの対応、販売反応の照会。
- 依存の向き：`productplan` から、`product`・`stock`・`sales`・`proposal` を読んでよい。**外から `productplan` へは依存させない**（一方向）。ArchUnit の「許す向き」の表に足してある。
- 他のコンテキストの集約の中はたどらない（既存の規則のまま）。必要な値は、相手が値オブジェクトで公開する。

## 検討した案

| 案 | 結果 | 理由 |
| :--- | :--- | :--- |
| A. `product` に置く | 却下 | `stock → product`（既存）に加え、企画がロット・売上・提案を読むので `product → stock`、`sales`、`proposal` ができ、循環する |
| B. `stock` に置く | 却下 | 企画は、在庫の管理ではなく、商品の開発の流れ。企画から商品登録（`product`）へ進むと、`stock → product` の向きに加え、販売を読む向きが増える |
| C. 新しいコンテキスト | **採用** | 向きが `productplan` から外への一方向で、循環しない。企画の言葉（企画・試作・採否）を、ユビキタス言語として分けて持てる |

## 結果

- 良い点：循環しない。企画の変更が、商品・在庫・売上に波及しない。
- 悪い点：コンテキストが 1 つ増え、パッケージと表が増える。向きを足すときは、ADR で決めてから表に足す（今回がその手続き）。
- 守る仕組み：`ArchitectureRules` の「許す向き」の表（`productplan` の行）と、層の規則（`productplan.domain` など）。
