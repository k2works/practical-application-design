---
type: Report
title: "IT23 完了報告書"
description: "IT23（Phase 2 の最初。販路の一般化 ADR-016 と入荷登録 US-30、Bolt 89-1〜91-2）の実績と品質。"
tags: [report, iteration, it23]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-24T07:14:29Z }
sources:
  - id: iteration-plan-23
    resource: /development/iteration_plan-23.md
    title: "IT23 Bolt 計画"
  - id: retrospective-23
    resource: /development/retrospective-23.md
    title: "IT23 ふりかえり"
  - id: it23-review
    resource: /review/sales-management_it23_review_20261224.md
    title: "IT23 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-24T07:58:18Z }
---

# IT23 完了報告書

## エグゼクティブサマリー

Phase 2 の最初の IT として、(1) ADR-016 の販路の一般化（売上の発生元を伝票の種別と番号の 2 列に移し、集計から販路の固定を外す）と、(2) 入荷登録（US-30。stock コンテキスト、入荷・在庫ロット・入出庫履歴、S-14 の画面、操作「入荷の記録」、マニュアル第 12 章）を実装した。6 つの Bolt を、ローカルでコミットした。**push 済み（`ec72ce5e`）。GitHub への同期と人の確認（verify）は、まだ行っていない。**

## 達成状況

| Bolt | 内容 | コミット | 状態 |
| :--- | :--- | :--- | :--- |
| 89-1 | 売上の発生元の移行（ADR-016） | 9338ed6a | 完了 |
| 89-2 | 売上の集計から販路の固定を外す | c6b225ea | 完了 |
| 90-1 | stock のドメイン（入荷・在庫ロット・受領の判定） | 8d484dca | 完了 |
| 90-2 | 入荷の永続化（表、採番、リポジトリ、応用層、監査） | deb33cbc | 完了 |
| 91-1 | S-14 入荷登録の画面と認可 | a9c79479 | 完了 |
| 91-2 | E2E、マニュアル第 12 章、設計書への反映 | 4eca4d00 | 完了 |
| 91-2 補 | SonarQube の指摘の解消 | 43699616 | 完了 |

レビュー後の対応（仕入先の確認、テスト 3 件、マニュアルの訂正）は、このあとのコミットに含む。

## 品質

- 全ゲート `clean check postgresTest e2eTest manualCapture guidedTour`：成功（9 分 12 秒、Bolt 91-2 時点）
- SonarQube Quality Gate：PASS（新規違反 0、新規コードのカバレッジ 94.9%、重複 0%、Bug 0、Vulnerability 0。Security Hotspot 1 件は既存）
- OKF：ERROR 0 / WARN 16（既存）
- CI：success（`ec72ce5e` を push した Sales Management CI の 5 ジョブすべて：テストと静的解析、PostgreSQL の検証、E2E、設計ドキュメントの生成、依存の脆弱性の検査）

## レビュー結果

5 視点のレビュー（`docs/review/sales-management_it23_review_20261224.md`）。高の指摘 11 件（重複を含む）のうち、5 件を対応した。product の SQL の販路固定、牛の個体識別番号、納品書・入荷日、欠品の表し方、訂正の手段は、IT24 の入口に持ち越した（理由と方針はレビューに記載）。

## ユーザーマニュアル

画面を足したため更新した（第 12 章、付録 B の B.9、役割の表、索引、キャプチャ 3 枚。専務のメニューに「入荷」が増えたため、既存のキャプチャも撮り直した）。第 12 章は draft で、人の確認で verify する。

## 課題と残作業

- GitHub の Issue・マイルストーンの同期（US-30）
- 人の確認：ADR-016、第 12 章、IT23 の文書の `verify`
- 職人・専務への確認（個体識別番号、数量の単位、訂正、仕入先、倉庫の名前）
- Phase 1 の導入、EC 基盤の選定（人の作業）

## 次のイテレーションへの引き継ぎ

ふりかえり（`retrospective-23.md`）の「次への引き継ぎ」を参照。
