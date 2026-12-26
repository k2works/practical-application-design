---
type: Plan
title: "Bolt 106-2 計画 - EC 注文の表の移行と保管庫"
description: "IT27 の US-36。EC 注文・明細・EC 顧客・状態履歴・EC 商品対応の表（追記だけ）と保管庫を作り、同じ注文番号の二重を表で防ぐ。スキーマ変更は draft で進め、IT27 の終わりにまとめて承認を求める。"
tags: [plan, bolt, it27, us-36, ecorder]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-26T04:11:43Z }
sources:
  - id: it27-plan
    resource: /development/iteration_plan-27.md
    title: "IT27 Bolt 計画"
  - id: bolt-106-1
    resource: /development/bolt_106-1_plan.md
    title: "Bolt 106-1 計画"
---

# Bolt 106-2 計画 - EC 注文の表の移行と保管庫

## 範囲

- 表（すべて追記だけ。`[append-only]`）：`EC注文データ`（EC 注文番号に一意制約）、`EC注文明細データ`、`EC顧客データ`（注文ごとに 1 行。個人情報）、`EC注文状態履歴データ`、`EC商品対応データ`（EC の商品コードごとに、いちばん新しい行が現在の対応）
- 状態は列に持たず、状態履歴の最後の行から導く（IT24〜26 と同じ）。取込済 → 顧客確定 → 取込済（解除）と戻るので、同じ状態を 1 回に限る制約は付けない
- 保管庫（ドメインの契約）：`EC注文リポジトリ`、`EC商品対応リポジトリ`。実装は `ecorder.datasource`
- 排他：EC 注文の状態の変更は、advisory lock（空間 `EC注文`。Bolt 105-2 で分けた）で、同じ注文番号への同時の操作を直列にする。取込の二重は、一意制約と「無いときだけ追記」で防ぐ（同時 6 本でも 1 件。PostgreSQL テストで確認）
- 採番は要らない（注文番号は EC が付ける）。受信口は 106-3、画面は 106-5

## ステップ

- [x] 失敗するテスト（PostgreSQL）：取り込めて読み戻せる、同じ注文番号の二度目は取り込まない（同時でも 1 件）、状態を履歴から導く、対応表は新しい行が現在になる
- [x] 失敗するテスト：追記だけの表の印（`DatabasePermissionTest`）と表の持ち主（`表の持ち主Test`）に EC の表を足す
- [x] 移行 SQL（draft）、リポジトリの契約、Mapper・データソース
- [x] `check` と PostgreSQL テストが緑。コミット

## 承認ゲート（IT27 の最後にまとめて）

スキーマ変更（5 つの表の追加）。個人情報の表（EC 顧客）を含む。
