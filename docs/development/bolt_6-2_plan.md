---
type: Plan
title: "Bolt 6-2 ステップ計画 - 下書きの評価 API"
description: "IT1 の Bolt 6-2（US-11）。記録せずに、下書きの明細の金額・合計・確定できるかを返す API。"
tags: [plan, bolt]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画"
  - id: backend
    resource: /design/architecture_backend.md
    title: "バックエンドアーキテクチャ"
---

# Bolt 6-2 ステップ計画 - 下書きの評価 API

## ゴール

画面は金額を計算しません。下書きを送ると、明細の金額と合計、確定できるかと理由が返ります。何も記録しません。

| 項目 | 内容 |
| :--- | :--- |
| 時期 | IT1 の 2/5 の分（2026-12-14 に前倒し） |
| ゲート | 密（goal の実行中のため、承認は後でまとめて受ける） |
| 承認が必要な操作 | 新規ファイル |

## 範囲

| 含める | 含めない（担当） |
| :--- | :--- |
| `POST /api/v1/retail-sales/preview` | 顧客と支払手段（IT2、IT4） |

## 作り方（承認の対象）

| 項目 | 内容 |
| :--- | :--- |
| 要求 | `{lines:[{productCode, quantity}]}` |
| 応答 | 明細（商品名、販売単位、個数、単価、金額）、`subtotal`、`tax`、`totalIncludingTax`、`confirmable`、`reasons` |
| 販売できない明細 | 応答を返し、`confirmable=false` と理由を返す |

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. API のテスト（金額、理由、記録しないこと、CSRF）を書き、失敗を確認する
- [x] 2. サービス、API を作る
- [x] 3. 完了の確認と記録（2026-12-14 承認）

## 完了の判定

- [x] 記録せずに、金額と確定の可否を返す

## 結果（2026-12-14 実施）

| 確認 | 結果 |
| :--- | :--- |
| `check` | 成功 |

## 計画との違い

- 業務ルール違反の応答は 422 の Problem Details にした。コードの欄は、区別が要る 7-1 で足す
- SonarQube の解析は、Bolt ごとではなく IT1 の Bolt 4-1〜7-2 をまとめて実施した。指摘 6 件を直し、Quality Gate は PASS（Bug 0、Code Smell 0、カバレッジ 97.4%）

## AI の仮定

| # | 仮定 | 違う場合の影響 |
| :--- | :--- | :--- |
| 1 | 販売できない商品を含む下書きは、その明細を外して合計する | 画面の表示 |

## リスク

| リスク | 対策 |
| :--- | :--- |
| 評価が遅い（NFR-P-14 は 300ms 以内） | IT4 の性能の確認で測る |
