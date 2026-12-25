---
type: Plan
title: "Bolt 1-1 ステップ計画 - ビルドとアーキテクチャテストの骨組み"
description: "Phase 0 の最初の Bolt。Gradle・Java 25・Spring Boot の骨組み、ArchUnit、品質ツールを用意し、ドメイン層の依存違反でビルドが失敗する状態にする手順。"
tags: [plan, bolt]
status: draft
generated: { by: claude-code/claude-opus-5-6, at: 2026-12-25T06:35:14Z }
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画"
  - id: architecture-backend
    resource: /design/architecture_backend.md
    title: "バックエンドアーキテクチャ"
  - id: test-strategy
    resource: /design/test_strategy.md
    title: "テスト戦略"
---

# Bolt 1-1 ステップ計画 - ビルドとアーキテクチャテストの骨組み

## ゴール

`./gradlew check` が Java 25 で成功し、ドメイン層の依存違反を入れると失敗する。

| 項目 | 内容 |
| :--- | :--- |
| 時間 | 半日以内 |
| 承認 | 2026-12-25 に開発者が承認（条件：`case-1/take-1` と同様の構成で進める） |

## 範囲

| 含める | 含めない（担当の Bolt） |
| :--- | :--- |
| Gradle の構成、起動クラス、パッケージの骨組み | DB、Flyway、Testcontainers、SchemaSpy（1-2） |
| ArchUnit、Checkstyle、PMD、SpotBugs、JaCoCo、PIT、JIG | GitHub Actions、Cucumber、Playwright、SonarQube（1-3） |
| コマンドの記録 | 画面、認証、業務のコード（IT1） |

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. ビルドの骨組み
  - [x] 1.1 `apps/accounting/` に Gradle（Kotlin DSL）のビルド定義と Wrapper を作る。版は `gradle/libs.versions.toml` にまとめる
  - [x] 1.2 コンテキストが起動するテストを書いて失敗を確認し、起動クラスを作って成功させる
- [x] 2. アーキテクチャテスト（Red → Green）
  - [x] 2.1 違反の見本で、各規則が違反を検出することを確かめる
  - [x] 2.2 パッケージの依存を、設計で決めた向きだけに限る
  - [x] 2.3 本体のパッケージに適用して成功させる
- [x] 3. 品質ツール
  - [x] 3.1 Checkstyle、PMD（オブジェクト指向開発ガイドの規則を含む）、SpotBugs、JaCoCo、PIT
  - [x] 3.2 JIG で設計ドキュメントを生成する
- [x] 4. 完了の確認と記録
  - [x] 4.1 ドメインに Spring の参照を一時的に入れ、`./gradlew check` が失敗することを確認して戻す
  - [x] 4.2 結果を本書に記録し、設計と違う点は `docs/design/` を直す
- [?] 5. 性質テストのライブラリ（jqwik）の判断。下の「判断が必要なこと」

## 結果（2026-12-25 実施）

| 確認 | 結果 |
| :--- | :--- |
| `clean check`（Java 25.0.1、Gradle 9.9.4、Spring Boot 4.2.0） | 成功。テスト 20 件 |
| ドメインから Spring を参照 | アーキテクチャテストが失敗し、ビルドが止まる |
| Checkstyle、PMD、SpotBugs | 違反を含む一時的なクラスを、3 つとも検出した |
| PIT | 一時的なドメインのクラスで、変異 2 件をすべて検出した |
| JIG | 一時的なドメインの型が、生成したデータに出た |

確認に使った一時的なクラスは消しています。カバレッジの下限は、ドメインのコードができる IT1 で有効にします。利用者・監査への依存の向きは設計で決めていないため、今は禁止にしています。必要になる Bolt 2-2 以降で決めます。

Java のソケットの作成が、一時フォルダ（`AppData` の下）の都合で失敗する環境があります。`Unable to establish loopback connection` と出てビルドが始まらない場合は、環境変数 `TEMP` と `TMP` を別のフォルダにして実行します。

## 骨組み

```text
apps/accounting/
  settings.gradle.kts、build.gradle.kts、gradle/、config/
  src/main/java/com/example/accounting/
    AccountingApplication.java
    shared/      共有カーネル
    master/      マスタ
    period/      会計期間
    journal/     仕訳
    ledger/      元帳・試算表
    closing/     月次決算
    statement/   財務諸表
    security/    利用者・監査
      （各パッケージは domain、application、presentation、datasource）
  src/test/java/com/example/accounting/
    architecture/  アーキテクチャテストと違反の見本
```

## `case-1/take-1` に合わせた点と、変えた点

| 項目 | 内容 |
| :--- | :--- |
| 合わせた点 | フォルダ構成、版、品質ツールと規則、アーキテクチャテストの書き方、日本語のクラス名、JIG の設定 |
| 依存の向きの規則 | 先行案件では後から足した規則を、最初から入れる。向きは[バックエンドアーキテクチャ](../design/architecture_backend.md) 6.1・6.2 に従う |
| 月次決算 | 独自の永続データを持たない設計のため、`datasource` を作らない |

## 判断が必要なこと

性質テストは、設計では jqwik を候補にしています。2026-12-25 に[公式のリリースノート](https://jqwik.net/release-notes.html)を確認したところ、次の問題があり、この Bolt では追加しません。

- 1.10 以降は、AI のコーディングエージェントと使うことを開発元が強く非推奨としている。本プロジェクトは AI-DLC なので当てはまる
- 最新の 1.10.2 も JUnit Platform 1.x を前提にしている。本プロジェクトは JUnit 6 を使う

使うのは Bolt 5-1 です。それまでに次から選びます。

| 案 | 内容 |
| :--- | :--- |
| A（推奨） | ライブラリを足さず、JUnit のパラメータ化テストと、種を固定した乱数の生成器で書く。反例の自動の縮小はない |
| B | jqwik 1.9.3 を使う。非推奨の対象になる前の版だが、更新は見込めず、JUnit 6 での動作確認が要る |
| C | 別の性質テストのライブラリを調べて選ぶ |
