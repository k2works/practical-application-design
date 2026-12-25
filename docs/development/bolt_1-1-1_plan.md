---
type: Plan
title: "Bolt 1-1-1 ステップ計画 - ビルドとアーキテクチャテストの骨組み"
description: "最初の Bolt。Gradle・Java 25・Spring Boot の骨組み、品質ツール、アーキテクチャテスト、設計文書の生成を用意し、ドメイン層の依存違反でビルドが失敗する状態にする手順。"
tags: [development, bolt, ai-dlc]
status: draft
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画 - ウォーキングスケルトン"
  - id: architecture-backend
    resource: /design/architecture_backend.md
    title: "バックエンドアーキテクチャ"
  - id: tech-stack
    resource: /design/tech_stack.md
    title: "技術スタック選定"
generated: { by: claude-code/2.1.352, at: 2026-12-25T07:05:34Z }
---

# Bolt 1-1-1 ステップ計画 - ビルドとアーキテクチャテストの骨組み

## ゴール

`./gradlew check` が Java 25 で成功し、ドメイン層の依存違反を入れると失敗する。

| 含める | 含めない（担当の Bolt） |
| :--- | :--- |
| Gradle の構成、起動クラス、品質ツール、アーキテクチャテスト、JIG | DB、Flyway（1-1-2） |
| コマンドの記録 | Cucumber、Playwright、GitHub Actions（1-1-3）、認証（1-1-4） |

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. ビルドの骨組み
  - [x] 1.1 `apps/production-management/` に Gradle（Kotlin DSL）と Wrapper を作る。版は `gradle/libs.versions.toml` にまとめる
  - [x] 1.2 起動のテストを書いて失敗を確認し、起動クラスを作って成功させる
  - [x] 1.3 Checkstyle、PMD、SpotBugs、JaCoCo を組み込み、違反を検出することを確かめる
- [x] 2. アーキテクチャテスト（Red → Green）
  - [x] 2.1 違反する見本を作り、ドメインが他の層とフレームワークを参照しないことを検出する
  - [x] 2.2 層の依存の向き、パッケージ間の依存（[バックエンド](../design/architecture_backend.md)の 6.3）、循環
  - [x] 2.3 本体のパッケージの骨組みに適用して成功させる
- [x] 3. 設計文書の生成（JIG）と、手元の SonarQube での解析の設定
- [?] 4. 完了の確認。ドメインに Spring の参照を一時的に入れて失敗を確かめ、結果を本書に記録する

コミットはステップの単位で分けます。

## 版の一覧

| 対象 | 版 |
| :--- | :--- |
| Java | 25（手元は 25.0.1） |
| Gradle（Wrapper） | 9.9.4 |
| Spring Boot | 4.2.1（修正版。事例 1 は 4.2.0） |
| ArchUnit | 1.5.1 |
| Checkstyle、PMD、SpotBugs（プラグイン） | 14.5.0、7.30.0、4.10.5（6.5.15） |
| JaCoCo | 0.8.16 |
| jMolecules（ArchUnit との連携） | 2.1.0（0.34.0） |
| JIG | 2026.11.1 |
| SonarQube の Gradle プラグイン | 7.6.0.18749 |

事例 1 の版を出発点にします。Web などの依存は、使う Bolt で足します。

## 骨組み

```text
apps/production-management/
  settings.gradle.kts、build.gradle.kts、gradle/、config/
  src/main/java/com/example/productionmanagement/
    ProductionManagementApplication.java
    shared/ master/ sales/ planning/ production/
    quality/ inventory/ shipping/ metrics/ identity/
      （shared 以外は domain、application、presentation、datasource）
  src/test/java/com/example/productionmanagement/
    architecture/  アーキテクチャテストと違反の見本
```

パッケージ名は英語、クラス・メソッド・列挙型の名前は日本語の業務用語にします。

## 結果

### ステップ 1（2026-12-25）

| 確認 | 結果 |
| :--- | :--- |
| 起動クラスがない状態の `./gradlew test` | 失敗（Red） |
| 起動クラスを作った後の `./gradlew check` と `bootJar` | 成功（Java 25.0.1） |
| 違反を含む一時的なクラス（日本語の名前） | Checkstyle 3 件、PMD 2 件、SpotBugs 3 件を検出。名前は誤検知しない。確認の後に消した |
| Gradle Wrapper と配布物 | 公式のチェックサムと一致 |

- 事例 1 から、Wrapper、Checkstyle、PMD（オブジェクト指向開発ガイドのルールを含む）、SpotBugs の設定を引き継ぎました。変異テストは、MVP の後に足すため入れていません。
- Claude のデスクトップアプリから実行すると、Gradle が「Could not connect to the Gradle daemon」で失敗します。Java が一時フォルダに作る通信用のソケットに接続できないためです。環境変数 `JAVA_TOOL_OPTIONS=-Djdk.net.unixdomain.tmpdir=<ユーザーのフォルダ>` を付けると動きます。ふだんのターミナルで起きるかは確かめていません。

### ステップ 2〜4（2026-12-25）

| 確認 | 結果 |
| :--- | :--- |
| 違反の見本 14 種と、設計どおりの見本 | 規則がない状態で失敗（コンパイルエラー）を確認し、規則を作って成功 |
| 本体への適用 | 成功。テストは全部で 33 件 |
| ドメインに Spring の参照を一時的に入れる | `ドメインは他の層とフレームワークを参照しない` が失敗し、ビルドが止まる |
| `./gradlew jigReports` | 成功。一時的なドメインの型が用語集とドメインモデルに出る |
| `./gradlew clean check` | 成功 |
| SonarQube の解析 | **未実施**。この作業フォルダの `.env` に `SONAR_TOKEN` がない |

- パッケージ間の依存は、[バックエンドアーキテクチャ](../design/architecture_backend.md)の 6.3 の表をそのまま規則にしました。他のパッケージからは `domain` だけを参照できます。
- 規則は、対象のクラスがまだなくても成功します。規則が効くことは、違反の見本で確かめています。
- 他のパッケージの集約の中をたどらない規則は、公開する窓口ができる Bolt 1-3 で足します。
