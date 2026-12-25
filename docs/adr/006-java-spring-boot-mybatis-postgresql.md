---
type: ADR
title: "ADR-006: Java・Spring Boot・MyBatis・PostgreSQL で構成し、Lombok と JPA は採らない"
description: "言語を Java 25、基盤を Spring Boot 4.2、永続化を MyBatis、データストアを PostgreSQL とし、金額は BigDecimal を値オブジェクトに包んで扱う決定。Lombok・JPA・Kotlin は採らない。"
tags: [adr, tech-stack, backend, database]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-25T00:00:00Z }
sources:
  - id: tech-stack
    resource: /design/tech_stack.md
    title: "技術スタック選定"
  - id: architecture-backend
    resource: /design/architecture_backend.md
    title: "バックエンドアーキテクチャ"
---

# ADR-006: Java・Spring Boot・MyBatis・PostgreSQL で構成し、Lombok と JPA は採らない

[技術スタック選定](../design/tech_stack.md) の確定案のうち、言語・基盤・永続化・データストアを一つの決定として記録する。

日付: 2026-12-25

## ステータス

提案中（承認ゲートはイテレーション末にまとめて承認する。バージョンは着手時点のサポート状況で最終確認する）

## コンテキスト

制約は、約 31 名の会社で利用者が少数、仕訳が少量で月末に集中すること、運用担当を置かない開発者 2 名の体制、クラウド利用料が月額数万円程度であること（[インセプションデッキ](../strategy/inception-deck.md)）。構造はドメインモデル・三層・モジュラーモノリス（[ADR-004](004-domain-model-modular-monolith.md)）、DB は第 3 部に準拠し確定仕訳を追記のみで扱う（[ADR-005](005-database-design-follows-practical-database-design-part3.md)）。

技術の組は case-1（B 社 販売管理システム）と同じとする（確認済みの方針）。開発者の習熟と参照資料の実績を再利用でき、立ち上げの時間を節約できる。会計向けには、金額と丸めの扱いを追加で決める必要がある。

## 決定

| 領域 | 選定 |
| :--- | :--- |
| 言語 | Java 25（LTS） |
| 基盤 | Spring Boot 4.2（4.2.0 で開始）。サポート期間が約 1 年と短いため、年 1〜2 回のマイナー版の更新を保守の定常作業にする |
| 永続化 | MyBatis（SQL を明示し、オブジェクトとテーブルを別々に設計する） |
| データストア | PostgreSQL 18（または 17）。マイグレーションは Flyway |
| 金額・計算 | `BigDecimal` を金額の値オブジェクトに包む。丸めは 1 か所の部品に閉じ、`double`・`float` は使わない |
| 帳票出力 | CSV は Apache Commons CSV、PDF はサーバー側で HTML から生成する方式を第一候補（候補段階） |

- Spring のアノテーションはアプリケーション層とインフラ層に限る。ドメイン層は Spring に依存させない（アーキテクチャテストで担保）
- 金額は円の整数（桁 0）を基本とし、小数を持つのは税額・比率・現在価値に限る（Phase 2・3）。割り算は桁数または `MathContext` を必ず指定する
- 金額の等価比較は `compareTo` を使う。ドメインで `BigDecimal` を直接足し引きしない

### 代替案

| 代替案 | 採らない理由 |
| :--- | :--- |
| JPA（Hibernate） | オブジェクトと表を別々に設計する方針、確定仕訳の追記のみ、行の更新ロックの SQL による明示と相性が悪い |
| Lombok | getter・setter を作らない方針に反する。record で足りる |
| Kotlin | 開発者の習熟と参照資料の実績で Java が優る。2 言語を持つ費用が小さな体制に重い |
| NoSQL | 整合性と制約（外部キー、CHECK、権限）が設計の要 |
| 既製の会計パッケージ・SaaS | 仕訳を唯一の事実として費用区分と製品別損益を一つながりにする目的に対して、自由度が足りない |

## 影響

### ポジティブ

- record・enum・sealed でドメインの型を素直に書け、静的型がリファクタリングの安全網になる
- SQL を明示でき、追記のみの表、赤黒、残高の UPSERT、`FOR UPDATE` による行ロックを扱いやすい
- 参照資料の実績をそのまま再利用できる

### ネガティブ

- Spring Boot のサポート期間が短く、更新作業が定常的に発生する
- MyBatis ではオブジェクトと表の対応を手で書く量が増える（日本語の列名の結果対応を含む）
- 参照資料は Spring Boot 4.0.0 を使うが、4.0 は 2026-12-31 でサポートが切れるため、そのまま採用せず着手時点の最新の 4.x を選ぶ必要がある

## コンプライアンス

- ArchUnit で「ドメインが Spring・MyBatis に依存しない」「ドメインで `BigDecimal` の演算子メソッドを直接呼ばない」「`double` を金額に使わない」を検査する
- 性質テスト（jqwik）で、貸借の一致、分割した金額の和が元の金額に戻ることを確かめる
- 依存の版とサポート期限を四半期ごとに確認する

## 備考

- 著者: k2works
- 関連ドキュメント: [技術スタック選定](../design/tech_stack.md) 3・4・12 章
- 関連 ADR: [ADR-004](004-domain-model-modular-monolith.md)、[ADR-005](005-database-design-follows-practical-database-design-part3.md)、[ADR-009](009-h2-for-development-and-acceptance-tests.md)
- case-1 の ADR-007 に相当する。H2 の扱いは ADR-009 に分けた
