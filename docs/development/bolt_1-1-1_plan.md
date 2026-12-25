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
generated: { by: claude-code/2.1.352, at: 2026-12-25T06:53:24Z }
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

- [-] 1. ビルドの骨組み
  - [ ] 1.1 `apps/production-management/` に Gradle（Kotlin DSL）と Wrapper を作る。版は `gradle/libs.versions.toml` にまとめる
  - [ ] 1.2 起動のテストを書いて失敗を確認し、起動クラスを作って成功させる
  - [ ] 1.3 Checkstyle、PMD、SpotBugs、JaCoCo を組み込み、違反を検出することを確かめる
- [ ] 2. アーキテクチャテスト（Red → Green）
  - [ ] 2.1 違反する見本を作り、ドメインが他の層とフレームワークを参照しないことを検出する
  - [ ] 2.2 層の依存の向き、パッケージ間の依存（[バックエンド](../design/architecture_backend.md)の 6.3）、循環
  - [ ] 2.3 本体のパッケージの骨組みに適用して成功させる
- [ ] 3. 設計文書の生成（JIG）と、手元の SonarQube での解析の設定
- [ ] 4. 完了の確認。ドメインに Spring の参照を一時的に入れて失敗を確かめ、結果を本書に記録する

コミットはステップの単位で分けます。

## 版の一覧

| 対象 | 版 |
| :--- | :--- |
| Java | 25（手元は 25.0.1） |
| Gradle（Wrapper） | 9.9.4 |
| Spring Boot | 4.2.0（4.2.1 が公開済み。ステップ 1 で決める） |
| ArchUnit | 1.5.1 |
| Checkstyle、PMD、SpotBugs（プラグイン） | 14.5.0、7.30.0、4.10.5（6.5.15） |
| JaCoCo | 0.8.16 |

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

各ステップの後に記録します。
