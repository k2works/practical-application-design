---
type: Report
title: "IT24 完了報告書"
description: "IT24（引当・出庫 US-32 と補充入庫 US-31、Bolt 92-1〜94-3）の実績と品質。"
tags: [report, iteration, it24]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-24T11:42:14Z }
sources:
  - id: iteration-plan-24
    resource: /development/iteration_plan-24.md
    title: "IT24 Bolt 計画"
  - id: retrospective-24
    resource: /development/retrospective-24.md
    title: "IT24 ふりかえり"
  - id: it24-review
    resource: /review/sales-management_it24_review_20261224.md
    title: "IT24 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-24T11:31:26Z }
---

# IT24 完了報告書

## エグゼクティブサマリー

Phase 2 の 2 つ目の IT として、(1) 先入先出の引当・出庫・取消（US-32。stock コンテキスト、S-15、操作「引当と出庫」、ADR-019 の排他制御、マニュアル第 13 章）と、(2) 製造指示なしの補充入庫（US-31 の補充入庫まで。S-16、操作「補充入庫」）を実装した。IT23 の返済（入荷用の商品検索の分離ほか）も済ませた。10 の Bolt を、ローカルでコミットした。**2026-12-24 に一括で承認を受け、push（`c3c1928b`）、GitHub 同期（Issue #34・#35 とマイルストーン IT24 をクローズ、Project の Status を Done）、文書の `verify` を行った。**

## 達成状況

| Bolt | 内容 | コミット | 状態 |
| :--- | :--- | :--- | :--- |
| 92-1 | IT23 の返済（入荷用の商品検索の分離、入力の長さの検査） | e95be9ba | 完了 |
| 93-1 | 引当のドメインと、ADR-019（案） | da3f1a06 | 完了 |
| 93-2 | 引当の表と保管庫、一意制約による排他（PostgreSQL の並行テスト） | b3ece21e | 完了 |
| 93-3 | 引当・出庫・取消の応用層 | 4b2f836b | 完了 |
| 93-4 | S-15 引当・出庫の画面と操作「引当と出庫」 | 62e06341 | 完了 |
| 93-5 | 引当・出庫の E2E、マニュアル第 13 章、設計書 | 46dcf822 | 完了 |
| 94-1 | 補充入庫のドメインと表と応用層 | 4929ee85 | 完了 |
| 94-2 | S-16 補充入庫の画面と操作「補充入庫」 | 37aedf65 | 完了 |
| 94-3 | レビュー指摘の対応（出庫と取消の競合ほか） | e80fe478 | 完了 |
| — | SonarQube の新規指摘の解消 | 65620026 | 完了 |

SP は、計画 11、実績 11（US-32 の 8 と US-31 の 3。US-31 は補充入庫まで。製造指示の部分は Phase 3）。

## 品質

- 全ゲート `clean check postgresTest e2eTest manualCapture guidedTour`：成功（7 分 57 秒、Bolt 94-2 時点）。Bolt 94-3 と Sonar の修正のあとは、`check postgresTest` と、引当・補充入庫・メニューの E2E を成功させた。
- SonarQube Quality Gate：PASS（新規違反 0、新規コードのカバレッジ 94.3%、重複 0.09%）。32 件の新規指摘を、3 回のスキャンで解消した。
- OKF：ERROR 0 / WARN 16（既存）
- CI：success（`c3c1928b` を push した Sales Management CI。文書サイト Deploy MkDocs は、`c3c1928b` と `0b937670` の両方が success。`0b937670` は文書だけの変更で、Sales Management CI の対象外）

## レビュー結果

5 視点のレビュー（`docs/review/sales-management_it24_review_20261224.md`）。高の 5 件（出庫と取消の競合、引当の内容画面、付録 B の誤り、残数の式の一致、出庫・取消の監査）を Bolt 94-3 で対応した。確定の POST のべき等化、候補の検索の絞り込みなどは、IT25 に持ち越した。現場の確認が要る 5 件は、専務・職人への確認のままにした。

## ユーザーマニュアル

画面を足したため更新した（第 13 章 13.1 引当、13.2 出庫・取消、13.3 補充入庫、付録 B の B.10・B.11 と早見表、役割の表、索引、キャプチャ 11 枚）。第 13 章は draft で、人の確認で verify する。

## 課題と残作業

- 人の承認（一括）：スキーマの移行（V20270706…、V20270707…）、認可の追加（操作「引当と出庫」「補充入庫」）、ADR-019 を accepted にする、push、GitHub の Issue #34・#35 のクローズとマイルストーン、IT24 の文書の `verify`
- 現場の確認（専務・職人）：用途ごとの残り日数、保管場所の区別、一部出庫と訂正、原料の選択肢と行数、牛の個体識別番号、数量の単位
- Phase 1 の導入、EC 基盤の選定（人の作業）

## 次のイテレーションへの引き継ぎ

ふりかえり（`retrospective-24.md`）の「次への引き継ぎ」を参照。
