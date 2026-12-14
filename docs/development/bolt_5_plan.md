---
type: Plan
title: "Bolt 5 ステップ計画 - 商品の検索"
description: "IT1 の Bolt 5（US-04 の一部）。名称の一部で、店頭で販売できる商品と現在の単価を返す API。"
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

# Bolt 5 ステップ計画 - 商品の検索

## ゴール

店舗スタッフの画面が、名称の一部で商品を探せます。結果に、販売単位と現在の単価が出ます。

| 項目 | 内容 |
| :--- | :--- |
| 時期 | IT1 の 2/3 の分（2026-12-14 に前倒し） |
| ゲート | 密（同上） |
| 承認が必要な操作 | 新規ファイル |

## 範囲

| 含める | 含めない（担当） |
| :--- | :--- |
| 名称の部分一致、販売単位、現在の単価 | 読みの検索の画面の作り込み、区分の絞り込み、よく売れる順、販売終了の除外の確認（IT3） |

## 作り方（承認の対象）

| 項目 | 内容 |
| :--- | :--- |
| API | `GET /api/v1/products?name=<名称の一部>` |
| 応答 | `[{productCode, name, saleUnit, unitPrice}]`。単価は円の整数 |

## ステップ

- [x] 1. API のテスト（一部の一致、該当なし、未ログイン）を書き、失敗を確認する
- [x] 2. コントローラーを作る
- [x] 3. 完了の確認と記録（2026-12-14 承認）

## 完了の判定

- [x] 名称の一部で、登録した商品が見つかる

## 結果（2026-12-14 実施）

| 確認 | 結果 |
| :--- | :--- |
| `check` | 成功 |
| `acceptanceWip` | 2 シナリオは検索を通り、まだ無い販売の確定で失敗する |

## 品質の確認

- SonarQube の解析は、Bolt ごとではなく IT1 の Bolt 4-1〜7-2 をまとめて実施した。指摘 6 件を直し、Quality Gate は PASS（Bug 0、Code Smell 0、カバレッジ 97.4%）

## AI の仮定

| # | 仮定 | 違う場合の影響 |
| :--- | :--- | :--- |
| 1 | 名称か読みのどちらかに一致すれば、結果に出す | 検索の条件 |
