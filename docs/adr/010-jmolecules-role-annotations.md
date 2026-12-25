---
type: ADR
title: "ADR-010: ドメインの型と層の役割は jMolecules の注釈で表す"
description: "集約ルート・値オブジェクトなどの型の役割と、層の役割を jMolecules の注釈で表し、付け忘れと集約どうしの直接の参照を ArchUnit で検査する決定。"
tags: [adr, architecture, domain-model]
status: draft
generated: { by: claude-code/claude-opus-5-6, at: 2026-12-25T08:20:00Z }
sources:
  - id: domain-model
    resource: /design/domain-model.md
    title: "ドメインモデル設計"
  - id: bolt-3-1
    resource: /development/bolt_3-1_plan.md
    title: "Bolt 3-1 ステップ計画"
---

# ADR-010: ドメインの型と層の役割は jMolecules の注釈で表す

日付: 2026-12-25

## ステータス

承認済み（2026-12-25、開発者）

## コンテキスト

型の役割（集約ルート、値オブジェクトなど）は、Javadoc に書くだけでは検査できません。集約どうしを識別子で参照する決まり（ドメインモデル設計 5）も、守れているかを確かめる手段がありませんでした。最初の業務の集約（勘定科目）を作る前に決めれば、直す型は `security` だけで済みます。

## 決定

- 型の役割は `jmolecules-ddd`、層の役割は `jmolecules-onion-architecture`（簡略版）の注釈で表します。
- ドメインの型（`<コンテキスト>.domain` と `shared`）のすべてに、役割を付けます。例外クラスは、当たる役割がないため除きます。
- 層の `package-info.java` に輪を、コンテキスト直下の `package-info.java` に `@BoundedContext` を付けます。
- 付け忘れ、輪の依存の向き、集約の識別子と参照を、ArchUnit で検査します。

| 注釈 | 対象 |
| :--- | :--- |
| `@AggregateRoot`、`@Identity` | 集約ルートと、その識別子の項目 |
| `@Entity` | 集約の中で、識別して変化を追うもの |
| `@ValueObject` | 上以外の record と enum |
| `@Repository` | 集約を出し入れするインターフェース |
| `@Service` | ドメインサービスと、インフラが実装する業務のインターフェース |

| 層 | 輪 |
| :--- | :--- |
| `domain`、`shared` | `@DomainRing` |
| `application` | `@ApplicationRing` |
| `presentation`、`datasource` | `@InfrastructureRing` |

## 影響

- 役割の付け忘れと、別の集約を直接持つ設計は、ビルドが失敗します。
- ドメイン層が、外部の注釈に依存します。参照してよい外部の型は、この 2 つの注釈だけです。
- `jmolecules-archunit` の版は、数字ではなく公開日で選びます。Maven Central が最新とする `1.6.0` は、2022 年の版です。

## 採らなかった案

| 案 | 理由 |
| :--- | :--- |
| 注釈を使わず Javadoc に書く | 付け忘れも、集約の参照も検査できない |
| 自前の注釈を作る | 定義と検査の規則を、自分で保守することになる |
| `case-1/take-1` の `@根拠`（ADR の番号を指す自前の注釈）も入れる | 必要な場所の Javadoc に書けば足りる |
