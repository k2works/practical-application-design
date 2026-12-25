---
type: Plan
title: "Bolt 6-2 ステップ計画 - 確定した仕訳の不変"
description: "確定した仕訳の変更と削除を、DB のトリガーで拒否する計画。スキーマの変更を含む。"
tags: [plan, bolt, journal, database]
status: draft
generated: { by: claude-code/claude-opus-5-6, at: 2026-12-25T11:42:53Z }
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画"
  - id: data-model
    resource: /design/data-model.md
    title: "データモデル"
  - id: adr-002
    resource: /adr/002-correct-confirmed-journals-by-reversal.md
    title: "ADR-002"
---

# Bolt 6-2 ステップ計画 - 確定した仕訳の不変

**この計画は承認待ちです。実装はまだ始めていません。**

## ゴール

確定した仕訳は、アプリケーションの誤りや直接の SQL でも、変更と削除ができない。

| 項目 | 内容 |
| :--- | :--- |
| 時間 | 半日以内 |
| ゲート | 密 |
| 前提 | Bolt 6-1 の完了 |
| 承認が必要な操作 | **スキーマの変更**（PostgreSQL にトリガーを足すマイグレーション。表と列は変えない） |

## 範囲

| 含める | 含めない（担当） |
| :--- | :--- |
| 確定した仕訳と明細の更新と削除を拒否するトリガー | 訂正の仕訳（IT3 以降） |
| 下書きを経ずに、確定の状態で直接登録することを拒否するトリガー | H2 のトリガー |
| アプリケーションの更新に「下書きのときだけ」の条件を付ける | — |

トリガーは PostgreSQL だけに入れます。H2 は開発と受け入れテストだけに使い、拒否の確認は `postgresTest` で行います（ADR-009）。

## ステップ

- [ ] 1. 更新、削除、直接の登録が拒否されるテストを PostgreSQL で書き、失敗を確かめる
- [ ] 2. トリガーのマイグレーションを作る ※承認（この計画の承認で兼ねる）
- [ ] 3. 6-1 の確定が、トリガーの下でも動くことを確かめる
- [ ] 4. 完了の確認と記録 ※承認

## 完了の判定

- [ ] 確定した仕訳と明細の更新・削除・追加が、所有者の利用者でも拒否される
- [ ] 下書きの確定と、下書きの削除は、これまでどおりできる
