---
type: ADR
title: "ADR-006: Java 25・Spring Boot 4.x・MyBatis・PostgreSQL で構成し、Lombok と JPA は採らない"
description: "言語・基盤・永続化・DB・テストの選定と、Spring Boot の約 1 年という短いサポート期間への対応（年次更新を定常作業にする）を記録する決定。運用専任者がいない C 社で、保守する部品を増やさない前提に立つ。"
tags: [adr, tech-stack, backend]
status: draft
generated: { by: claude-code/2.1.352, at: 2026-12-26T00:07:59Z }
sources:
  - id: tech-stack
    resource: /design/tech_stack.md
    title: "技術スタック選定"
  - id: adr-004
    resource: /adr/004-domain-model-modular-monolith-backend.md
    title: "ADR-004"
  - id: adr-005
    resource: /adr/005-database-design-follows-practical-database-design.md
    title: "ADR-005"
---

# ADR-006: Java 25・Spring Boot 4.x・MyBatis・PostgreSQL で構成し、Lombok と JPA は採らない

日付: 2026-12-25

## ステータス

提案中（設計レビューで確定する）

## コンテキスト

バックエンドの構成は ADR-004（ドメインモデルのモジュラーモノリス）と ADR-005（DB は参照資料に準拠し、製品在庫は受払履歴から導く）で決まっている。残るのは、その構成を実現する具体的な技術の選定である。制約は次のとおり。

- 開発者は 2 名専任（＋兼務 0.5）で、運用の専任者は置けない。技術の数と運用の費用を抑えたい
- クラウド利用料は月額 3〜10 万円。規模は従業員 60 名、同時 10〜15 人（仮定）で、一般的な Web アプリで足りる
- オブジェクトとテーブルを別々に設計し、追記のみの表（一覧は[データモデル設計](../design/data-model.md)の 9.5）・一意制約・日本語の列名を扱う
- 参照資料は Spring Boot 4.0.0 を使うが、4.0 の OSS サポートは 2026-12-31 に終わる。サポート期間が約 1 年と短い
- 品質特性の優先順位は、使用性、正確性、変更容易性、可用性、性能の順

## 決定

[技術スタック選定](../design/tech_stack.md) の第 3〜5 章のとおりとする。

- 言語は **Java 25（LTS）**。record・enum・sealed で、値オブジェクト・区分・状態（ロットの状態遷移など）を素直に書ける
- 基盤は **Spring Boot 4.x の、着手時点でサポート中の最新**（確認時点では 4.2.0）。参照資料の 4.0.0 はそのまま採らない
- 永続化は **MyBatis**。SQL を明示し、リポジトリの実装でオブジェクトと表を結ぶ
- DB は **PostgreSQL 18（マネージドサービスが未対応なら 17）**、版管理は **Flyway**、ビルドは **Gradle（Kotlin DSL）**
- ドメインの役割（エンティティ・値オブジェクト・集約・リポジトリ）は **jMolecules** で表す
- テストは JUnit 6（Spring Boot に従う）・AssertJ・Testcontainers・ArchUnit（テスト戦略に従う）。変異テスト（PIT）は MVP の後に足す。受け入れテストは BDD とし、Cucumber-JVM（日本語 Gherkin）と Playwright を使う。**開発・結合・受け入れ・E2E の DB も PostgreSQL（Docker、Testcontainers）に一本化**し、H2 は使わない（2026-12-25 に決定）
- **Lombok は採らない**。getter・setter を作らない方針に反し、record で足りる
- **JPA は採らない**。オブジェクトと表を 1 対 1 に近づけやすく、本設計の「別々に設計」と合わない
- Spring Boot のマイナー版の更新を **年 1〜2 回の定常作業**にする。依存の自動更新（Dependabot など）を使い、品質ゲートで確認する。期限は半年ごとに再確認する。更新の担当は運用要件で定める

### 代替案

| 代替案 | 採らない理由 |
| :--- | :--- |
| Spring Boot 4.0（参照資料の版） | 2026-12-31 でサポートが切れる |
| JPA（Hibernate） | 追記のみの表・一意制約・日本語の列名を SQL で明示したい。表とオブジェクトが 1 対 1 になる範囲が広がれば再検討 |
| Kotlin | 開発者の習熟と参照資料の実績で Java が優る。2 言語を持つ費用が 2 名の体制に重い |
| NoSQL | 外部キー・一意制約・権限が設計の要。追記のみの履歴を整合性つきで扱うのに関係データベースが素直 |
| 開発・受け入れ・E2E だけ H2 を使う | `NULLS NOT DISTINCT`・権限・行ロックが再現できず、移行ファイルが 2 系統になる。Docker なしで動く利点より、差による見落としと保守の費用が大きい |
| 生産管理パッケージ（ERP・MES） | コアは自社設計する方針（ADR-002）。C 社固有の計画・実績の運用に合わせる費用が見合わない |
| マイクロサービス・Kubernetes | 60 名の会社・運用専任なしに運用の費用が見合わない（ADR-004） |

## 影響

### ポジティブ

- 参照資料の実績を使いつつ、サポート切れの版を避けられる
- 追記のみ・一意制約（設備・日・段取順の重複）を、SQL で直接表現できる
- ドメイン層を Spring に依存させず、jMolecules と ArchUnit で構造を守れる
- 単一の実行物と少ない部品で、運用専任者なしでも保守できる

### ネガティブ

- Spring Boot の更新が毎年発生する。運用専任者がいないため、担当と時期を決めておかないと放置される
- MyBatis は SQL とマッピングを自分で書くため、JPA より記述量が増える
- 参照資料のコード（Lombok・4.0.0）はそのまま流用できず、書き換えが要る
- 開発機と CI に Docker が必須になる。コンテナの起動の分、DB を使うテストの立ち上がりが遅くなる（コンテナの使い回しで抑え、DB を使わないユニットテストを厚くする）
- Java 25 と Spring Boot 4 に各ツール（PIT・ArchUnit・jMolecules など）が対応しているかを、最初の Bolt で確かめる必要がある

## コンプライアンス

- 版の一覧は技術スタック選定の表を正とし、Gradle の定義の 1 か所に集める
- ドメイン層が Spring・MyBatis に依存しないことを、アーキテクチャテストで確認する
- ウォーキングスケルトンで、ビルド・品質ゲート・Testcontainers・Flyway が Java 25 で通ることを確認する（TSK-04）
- 半年ごとに各サポート期限を再確認し、期限の前に本 ADR を見直す

## 備考

- 関連 ADR: ADR-002、ADR-004、ADR-005、ADR-007、ADR-008
