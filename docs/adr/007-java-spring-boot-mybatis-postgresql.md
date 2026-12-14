---
type: ADR
title: "ADR-007: Java 25・Spring Boot 4.1 以降・MyBatis・PostgreSQL で構成し、Lombok と JPA は採らない"
description: "言語・基盤・永続化・DB・テストの選定と、Spring Boot の約 1 年という短いサポート期間への対応（年次更新を定常作業にする）を記録する決定。"
tags: [adr, tech-stack, backend]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-11T00:00:00Z }
sources:
  - id: tech-stack
    resource: /design/tech_stack.md
    title: "技術スタック選定"
  - id: adr-005
    resource: /adr/005-domain-model-modular-monolith-backend.md
    title: "ADR-005"
  - id: adr-006
    resource: /adr/006-database-design-follows-practical-database-design.md
    title: "ADR-006"
---

# ADR-007: Java 25・Spring Boot 4.1 以降・MyBatis・PostgreSQL で構成し、Lombok と JPA は採らない

日付: 2026-12-11

## ステータス

提案中（設計レビューで確定する）

## コンテキスト

バックエンドの構成は ADR-005（ドメインモデルのモジュラーモノリス）と ADR-006（DB は参照資料に準拠）で決まっている。残るのは、その構成を実現する具体的な技術の選定である。制約は次のとおり。

- 開発者は少数で、運用の専任者はいない。技術の数と運用の費用を抑えたい
- オブジェクトとテーブルを別々に設計し、追記のみの表・赤黒処理・排他制約・日本語の列名を扱う
- 参照資料は Spring Boot 4.0.0 を使うが、4.0 の OSS サポートは 2026-12-31 に終わる（4.1 は 2027-07-31）。サポート期間が約 1 年と短い

## 決定

[技術スタック選定](../design/tech_stack.md) の第 3〜5 章のとおりとする。

- 言語は **Java 25（LTS）**。record・enum・sealed で、値オブジェクト・区分・状態を素直に書ける
- 基盤は **Spring Boot 4.1 以降の最新 4.x**（2026-12-14 に 4.2.0 で開始）。参照資料の 4.0.0 はそのまま採らない
- 永続化は **MyBatis**。SQL を明示し、リポジトリの実装でオブジェクトと表を結ぶ
- DB は **PostgreSQL 18（マネージドサービスが未対応なら 17）**、版管理は **Flyway**、ビルドは **Gradle（Kotlin DSL）**
- テストは JUnit 6（Spring Boot に従う）・AssertJ・Testcontainers・ArchUnit・PIT（テスト戦略に従う）。受け入れテストは BDD とし、Cucumber-JVM（日本語 Gherkin）と Playwright for Java を使う
- **Lombok は採らない**。getter・setter を作らない方針に反し、record で足りる
- **JPA は採らない**。オブジェクトと表を 1 対 1 に近づけやすく、本設計の「別々に設計」と合わない
- Spring Boot のマイナー版の更新を **年 1〜2 回の定常作業**にする。依存の自動更新（Dependabot など）を使い、新しいマイナー版は公開から 1 か月を目安に取り込む（MyBatis・springdoc の対応版が出ない場合を除く）。期限は半年ごとに再確認する

### 代替案

| 代替案 | 採らない理由 |
| :--- | :--- |
| Spring Boot 4.0（参照資料の版） | 2026-12-31 でサポートが切れる |
| JPA（Hibernate） | 追記のみの表・排他制約・日本語の列名を SQL で明示したい。表とオブジェクトが 1 対 1 になる範囲が広がれば再検討 |
| Kotlin | 開発者の習熟と参照資料の実績で Java が優る。2 言語を持つ費用が重い |
| NoSQL・H2 | 外部キー・排他制約・権限が設計の要で、H2 では再現できない（開発とテストの H2 は [ADR-010](010-h2-for-development-acceptance-and-e2e.md) で置き換え） |
| マイクロサービス・Kubernetes | 45 名の会社に運用の費用が見合わない（ADR-005） |

## 影響

### ポジティブ

- 参照資料の実績を使いつつ、サポート切れの版を避けられる
- 追記のみ・赤黒処理・排他制約を、SQL で直接表現できる
- ドメイン層を Spring に依存させず、ArchUnit で守れる

### ネガティブ

- Spring Boot の更新が毎年発生する。保守の定常作業として計画に入れる
- MyBatis は SQL とマッピングを自分で書くため、JPA より記述量が増える
- 参照資料のコード（Lombok・4.0.0）はそのまま流用できず、書き換えが要る
- Java 25 に各ツール（PIT・ArchUnit など）が対応しているかを、最初の Bolt で確かめる必要がある

## コンプライアンス

- 版の一覧は技術スタック選定の表を正とし、Gradle の定義の 1 か所に集める
- ドメイン層が Spring・MyBatis に依存しないことを、アーキテクチャテストで確認する
- ウォーキングスケルトンで、ビルド・品質ゲート・Testcontainers・Flyway が Java 25 で通ることを確認する（TSK-04）
- 半年ごとに各サポート期限を再確認し、期限の前に本 ADR を見直す

## 備考

- 関連 ADR: ADR-005、ADR-006、ADR-008、ADR-009
