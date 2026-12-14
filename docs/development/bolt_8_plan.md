---
type: Plan
title: "Bolt 8 ステップ計画 - DDD アノテーション（jMolecules）の導入"
description: "技術課題の Bolt 8。ドメインの型の役割を jMolecules のアノテーションで表し、付け忘れと集約の参照の違反をテストで検出する。"
tags: [plan, bolt]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: strategy
    resource: /development/development_strategy.md
    title: "開発戦略"
  - id: domain-model
    resource: /design/domain-model.md
    title: "ドメインモデル設計"
---

# Bolt 8 ステップ計画 - DDD アノテーション（jMolecules）の導入

## ゴール

ドメインの型を開くと、集約ルート・エンティティ・値オブジェクトなどの役割が分かります。役割の付け忘れと、集約どうしの直接の参照は、テストが失敗して知らせます。

| 項目 | 内容 |
| :--- | :--- |
| 時期 | 2026-12-14（IT1 のクローズの後、IT2 の前） |
| ゲート | 密（語彙と範囲は 2026-12-14 に決定） |
| 承認が必要な操作 | 外部ライブラリの追加、新規ファイル |

## 決定（2026-12-14）

| 項目 | 内容 |
| :--- | :--- |
| 語彙 | jMolecules（`jmolecules-ddd`、テストに `jmolecules-archunit`） |
| 範囲 | 値オブジェクトを含む、ドメインの型の全部 |

## 作り方

| 項目 | 内容 |
| :--- | :--- |
| 付ける場所 | `<コンテキスト>.domain` と `shared` の型。役割に当たる語彙がない型（例外など）には付けない |
| 検査 | 役割の注釈がない型があると失敗する ArchUnit の規則と、jMolecules の DDD の規則 |
| ドメインの依存 | `org.jmolecules..` の注釈だけを許す |
| 変えないもの | 振る舞い、表の定義、画面 |

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. 依存を足し、jMolecules の語彙と規則が今の版（Java 25、ArchUnit 1.5.1）で使えることを確かめる
- [x] 2. 役割の注釈が無いと失敗する検査を書き、失敗を確認する
- [x] 3. 注釈を付け、DDD の規則を通す
- [x] 4. ADR-012 と開発戦略に、決めた理由と書き方を記録する
- [x] 5. 完了の確認と記録（2026-12-14 承認）

## 完了の判定

- [x] ドメインの型に、役割の注釈がそろっている（対象外は理由を記録する）
- [x] 注釈の無い型を足すと、テストが失敗する
- [x] `check`、`e2eTest`、`postgresTest`、CI が成功し、SonarQube の Quality Gate が PASS

## 結果（2026-12-14 実施）

| 確認 | 結果 |
| :--- | :--- |
| 注釈を付けた型 | 52（値オブジェクト 38、サービス 5、リポジトリ 5、集約ルート 4）。例外の 2 クラスは対象外 |
| コンテキスト | 6 つの直下に `package-info.java` を追加し、`@BoundedContext` を付けた |
| `check`、`e2eTest`、`postgresTest`、`jigReports` | 成功 |
| SonarQube | Quality Gate は PASS。依存の行の並びの指摘 1 件は直した |
| CI | 成功（コミット `39fac741`） |

## 計画との違い

- 依存の版は、はじめ Maven のメタデータが「latest」とする `jmolecules-archunit` 1.6.0 にした。実行時に失敗したため、現行の 0.34.0 にした
- コンテキスト直下の `package-info.java`（依頼により追加）は、配置の検査の対象から外した

## リスク

| リスク | 対策 |
| :--- | :--- |
| jMolecules の規則が、今の版や日本語の型で動かない | ステップ 1 で先に確かめ、動かなければ報告して止める |
| コンテキスト境界の崩れ（IT1 レビューの H12）は、注釈だけでは検出できない | この Bolt の対象外。IT2 の最初に規則を足す |
