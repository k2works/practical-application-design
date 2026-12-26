---
type: Plan
title: "Bolt 105-2 計画 - advisory lock の鍵の空間の分離と、付録 B・UI 設計 12 章の補完"
description: "IT27 の最初の Bolt。advisory lock の鍵を、企画の操作と日次ジョブで別の空間に分け、付録 B と UI 設計 12 章に US-27〜29 を補う（IT26 レビュー 15・18 の返済）。"
tags: [plan, bolt, it27, repayment]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-26T03:21:09Z }
sources:
  - id: it27-plan
    resource: /development/iteration_plan-27.md
    title: "IT27 Bolt 計画"
  - id: it26-review
    resource: /review/sales-management_it26_review_20261225.md
    title: "IT26 コードレビュー"
---

# Bolt 105-2 計画 - advisory lock の鍵の空間の分離と、付録 B・UI 設計 12 章の補完

## 経緯

PostgreSQL の advisory lock は、DB 全体で共有する数値（bigint 1 つ、または int 2 つ）を鍵にする。いまは、企画の操作が `hashtext(企画番号)`（int を bigint に広げた値）を、日次ジョブが固定の値（26,000,001）を、同じ bigint の空間で使っている。企画番号の hash がたまたま 26,000,001 になると、企画の操作が日次ジョブを止める（あるいはその逆）。IT27 で EC の受信が新しい排他を足す前に、**用途ごとに空間を分ける**（引数 2 つの形：空間、鍵）。

## ステップ

### A. 鍵の空間の分離

- [x] 失敗するテスト（PostgreSQL）：企画の操作の空間で、日次ジョブと同じ鍵の番号を持っていても、日次ジョブの排他が取れる
- [x] 共有の定数（`排他の空間`）を足し、企画の操作と日次ジョブの Mapper を、引数 2 つの形（空間、鍵）に変える
- [x] 既存の排他のテスト（日次ジョブの排他、企画の同時操作）が通る

### B. 文書の補完（IT26 レビュー 18）

- [x] 付録 B に、IT26 の文言（見送り・採用後の見送り、ギフトセットの紐づけ、期間の誤り、原価割れ）を足す
- [x] UI 設計 12 章（トレーサビリティ）に US-27〜29 を足す

### C. 仕上げ

- [x] 関連テストと `check` が緑。コミット

## 承認ゲート（IT27 の最後にまとめて）

この Bolt は、表・列を変えない。共有の定数の追加と Mapper の変更だけで、外部の振る舞いは変わらない。
