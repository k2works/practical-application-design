---
type: Plan
title: "Bolt 101-3 計画 - 商品企画の画面と権限"
description: "S-20 商品企画、S-21 企画の詳細、試作の記録の画面と、操作「商品企画」「試作の記録」の権限を作る。権限の追加は承認ゲートの対象で、IT26 の終わりにまとめて承認を求める。"
tags: [plan, bolt, it26, productplan, ui, authorization]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-25T07:55:13Z }
sources:
  - id: iteration-plan-26
    resource: /development/iteration_plan-26.md
    title: "IT26 Bolt 計画（Bolt 101-3、E10、E11）"
---

# Bolt 101-3 計画 - 商品企画の画面と権限

## 誰が・いつ・何を探すか（T109）

- 専務が、企画の一覧で「いま、どの企画が、どの状態か」を探し、詳細で試作の結果を見て採否を決める。
- 職人（工場）が、朝の仕込みのあと、タブレットで、試作の結果を残す。見るのは試作できる企画だけ。

## 設計の要点

- 画面：`/product-plans`（S-20。一覧と起こす）、`/product-plans/{番号}`（S-21。詳細と採否）、`/prototypes`（試作の記録。タブレット）。
- 権限：操作「商品企画」（経営・管理者）、操作「試作の記録」（工場・経営・管理者）。店舗スタッフは見ない。工場は企画の一覧・詳細・採否を見ない。
- 起こす・採否・試作の記録は PRG。誤りは、メッセージと入力を残して同じ画面に戻す。
- 原価の見込みは数字で、0 円以上。

## 承認ゲート（IT26 の終わりにまとめて）

認可の追加（移行 `V20270713090100__add_product_plan_permission.sql`、操作の追加）。

## ステップ

- [x] 1. 失敗する画面のテストと認可のテスト（全役割 × 全要求）
- [x] 2. 操作の追加、画面の権限、メニュー、移行
- [x] 3. 画面（S-20、S-21、試作の記録）
- [x] 4. UI 設計書の画面一覧、メニューの E2E の期待値
- [x] 5. `check postgresTest e2eTest` と Sonar（e2eTest の WebKit の 1 件は、全体実行のときだけ時間切れ。単独では成功）
