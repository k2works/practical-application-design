---
type: Plan
title: "Bolt 1-1-2 ステップ計画 - DB の利用者の分離と追記のみの保護"
description: "PostgreSQL のコンテナと Flyway を組み込み、移行用とアプリケーション用の DB 利用者を分けて、追記のみの表の更新が拒否される状態にする手順。承認の対象となる SQL の案を含む。"
tags: [development, bolt, ai-dlc, database]
status: draft
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画 - ウォーキングスケルトン"
  - id: data-model
    resource: /design/data-model.md
    title: "データモデル設計"
  - id: architecture-infrastructure
    resource: /design/architecture_infrastructure.md
    title: "インフラストラクチャアーキテクチャ"
  - id: test-strategy
    resource: /design/test_strategy.md
    title: "テスト戦略"
generated: { by: claude-code/2.1.352, at: 2026-12-25T07:25:12Z }
---

# Bolt 1-1-2 ステップ計画 - DB の利用者の分離と追記のみの保護

2026-12-25 に、SQL の案と「判断してほしい点」の提案を含めて、人が承認しました。

## ゴール

アプリケーション用の DB 利用者では、追記のみの表を更新も削除もできない。これを、本番と同じ PostgreSQL 18 のテストで確かめる。

| 項目 | 内容 |
| :--- | :--- |
| 時間 | 1 枠（半日） |
| ゲート | 密（ステップごとに人が確認する） |
| 承認が必要な操作 | スキーマ、DB の利用者と権限、ライブラリの追加 |

## 範囲

| 含める | 含めない（担当の Bolt） |
| :--- | :--- |
| 移行用とアプリケーション用の DB 利用者（テスト用） | ステージングと本番の利用者（19、20） |
| Flyway、移行の後の権限の付与、Testcontainers | 移行用タスク（19-2） |
| 採番マスタ、採番履歴データ、変更履歴データ | 監査ログデータ（利用者マスタを参照するので 1-1-4） |
| MyBatis の starter の動作の確認 | 採番の処理と初期データ（使い始める 1-2-1 から） |
| SchemaSpy による ER 図と表の説明の生成 | 変更履歴の自動記録（1-3-1） |

## スキーマ（承認の対象）

| 表 | 印 | アプリケーションの権限 |
| :--- | :--- | :--- |
| 変更履歴データ | `[append-only]` | SELECT、INSERT |
| 採番マスタ | `[no-delete]` | SELECT、INSERT、UPDATE |
| 採番履歴データ | `[no-delete]` | SELECT、INSERT、UPDATE |

| DB の利用者 | 名前 | 使う場所 |
| :--- | :--- | :--- |
| 所有者（移行用） | `prodmgmt_owner` | Flyway だけ |
| アプリケーション用 | `prodmgmt_app` | アプリケーション |

### SQL

次のファイルを正とします。

- [V20261225160000__create_common.sql](../../apps/production-management/src/main/resources/db/migration/V20261225160000__create_common.sql)
- [afterMigrate__grant_app_user.sql](../../apps/production-management/src/main/resources/db/callback/afterMigrate__grant_app_user.sql)

権限は、事例 1 と同じ `callback/afterMigrate__grant_app_user.sql` で付けます。移行のたびに、すべての権限を外してから、表の説明の末尾の印を見て付け直します。表の名前を書かないので、表を足しても直す必要がありません。

この案は、使い捨ての PostgreSQL 18 で次のことを確かめました。

- 表の作成と、権限の付与の 2 回の実行が成功する。
- アプリケーション用の利用者で、変更履歴データの UPDATE・DELETE・TRUNCATE が拒否される。
- 採番の 2 つの表の DELETE、表の作成と変更が拒否される。
- 採番履歴データへの追記と更新で、番号が 1、2 と進む。

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. 依存の追加
  - [x] 1.1 `mybatis-spring-boot-starter` 4.1.0、PostgreSQL の JDBC ドライバ、Flyway、Testcontainers（版は Spring Boot に従う）を足す
  - [x] 1.2 起動時の自動の移行を無効にし、Flyway を本番の jar に入れない
  - [x] 1.3 起動のテストを、アプリケーション用の利用者でコンテナに接続する形に直し、Spring Boot 4.2.1 で動くことを確かめる
- [x] 2. 権限のテスト（Red）
  - [x] 2.1 全テストで 1 つのコンテナを共有する土台を作る
  - [x] 2.2 変更履歴データに INSERT でき、UPDATE・DELETE・TRUNCATE が拒否される
  - [x] 2.3 採番の 2 つの表は UPDATE でき、DELETE が拒否される
  - [x] 2.4 表の作成と変更が拒否される
  - [x] 2.5 表の印が、データモデル設計 9.5 の一覧と一致する
- [x] 3. マイグレーション（Green）
  - [x] 3.1 上の SQL と、権限のコールバックを置く
  - [x] 3.2 空の DB に移行が通り、2 回目も成功して権限が変わらない
  - [x] 3.3 作成日時の既定値が、日本時間で入る
- [x] 4. SchemaSpy で、3 つの表の図と説明を生成する（`./gradlew schemaSpy`。事例 1 と同じ構成）
- [?] 5. 完了の確認と記録（人の承認待ち）
  - [x] 5.1 印を 1 つ外すと、テストが失敗することを確かめて戻す
  - [x] 5.2 データモデル設計（9.1、9.2、9.6）と開発戦略を直し、結果をこの文書に書く

## 完了の判定

- [x] `./gradlew check` が成功する（Docker が必要）
- [x] 追記のみの表の UPDATE・DELETE・TRUNCATE が、アプリケーション用の利用者で拒否される
- [x] 空の DB に移行が通り、繰り返し実行できる
- [x] SchemaSpy の図と説明が出る

## 結果（2026-12-25 実施）

| 確認 | 結果 |
| :--- | :--- |
| Spring Boot 4.2.1 と MyBatis の starter 4.1.0 | アプリケーション用の利用者で接続して起動する |
| 権限のテスト | 表を作る前は 12 件が失敗し、作った後に成功した |
| `./gradlew check` | 成功。テストは 47 件（48 秒） |
| 変更履歴データの印を外す | 4 件のテストが失敗する（確認の後に戻した） |
| `./gradlew schemaSpy` | 3 つの表の図と説明が出る。使い捨ての DB は残らない |
| 本番の jar | Flyway と Testcontainers が入っていない |
| SonarQube の解析 | Quality Gate は合格。Bug と Vulnerability は 0 件。依存の並びの指摘 1 件は直した |

**計画との違い**

- テストに限って、固定のパスワード（SpotBugs）と、1 つのテストでの複数の検証（PMD）の指摘を除外しました。事例 1 と同じです。
- SonarQube の Security Hotspot が 1 件残っています。依存ライブラリの検証ファイル（`verification-metadata.xml`）がないという指摘です。CI を作る Bolt 1-1-3 の計画で、入れるかどうかを決めます。
- カバレッジは 33.3% です。本体のコードが起動クラスだけなので、まだ目安になりません。
- 移行の SQL ファイルは jar に入ります。jar に Flyway がないので、アプリケーションが実行することはありません。

## 判断してほしい点

| # | 内容 | 提案 | 理由 |
| :--- | :--- | :--- | :--- |
| 1 | DB の利用者の名前 | `prodmgmt_owner`、`prodmgmt_app` | `production` は「本番」と読み違えやすい |
| 2 | 作成日時・更新日時の既定値 | 日本時間を明示する | サーバーの時刻は UTC なので、`CURRENT_TIMESTAMP` のままだと 9 時間ずれた値が入る |
| 3 | 区切らない採番（製品コードなど）の最後の番号の持ち方 | 採番履歴データに、年月を「-」として持つ | 事例 1 は採番マスタに `現在値` などを持つが、C 社の設計にはない。番号の置き場所が 1 つで済む |
| 4 | 採番マスタの印 | `[no-delete]` | 設計 9.5 の「各マスタ」に当たると読んだ。事例 1 では印がない |

## リスク

| リスク | 対策 |
| :--- | :--- |
| MyBatis の starter が Spring Boot 4.2.1 で動かない | ステップ 1.3 で最初に確かめる。動かなければ止まって相談する |
| Docker が動いていないと `check` が失敗する | 開発戦略に前提として書く。CI（1-1-3）は Docker が使える環境にする |
| 半日で終わらない | ステップ 4 を `1-1-2-1` として分ける |
