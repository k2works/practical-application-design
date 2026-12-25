---
type: Plan
title: "Bolt 100-1 計画 - 監査の接続の持ち方（ADR-021）"
description: "引当などの書き込みが、業務の接続を持ったまま監査の 2 本目の接続を待って行き詰まる問題を、監査専用の小さな接続プールで直す。負荷の計測を既定の接続の数（10）で失敗 0 件にする。"
tags: [plan, bolt, it26, audit, connection-pool]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-25T04:38:04Z }
sources:
  - id: iteration-plan-26
    resource: /development/iteration_plan-26.md
    title: "IT26 Bolt 計画（Bolt 100-1、決定 E1）"
  - id: load-test
    resource: /operation/load_test.md
    title: "負荷試験の手順（同時 30 人）"
verified:
  - { by: human:k2works, at: 2026-12-25T04:49:07Z }
---

# Bolt 100-1 計画 - 監査の接続の持ち方

IT26 の計画のタスク 1.1、1.2（決定 E1、ふりかえり T110）。

## 問題

監査の記録は、業務の取引のコミットの後（`afterCommit`）に、別の取引（`REQUIRES_NEW`）で書く（NFR-A-21）。Spring は `afterCommit` の間、業務の接続をまだ返していない。そのため、1 件の書き込みの要求が、業務の接続を持ったまま、同じプールから 2 本目の接続を待つ。同時の書き込みが接続の数（既定 10）に近づくと、全員が 2 本目を待って行き詰まり、30 秒で失敗する（IT25 の負荷の計測）。

## 設計の要点

- 監査の書き込みだけが使う、小さな専用の接続プール（既定 3 本）を持つ。業務のプールとは別。
- 待ちが循環しない理由：業務の接続を持つ要求は、監査のプールの接続を待つ。監査のプールの接続を持つ処理は、ほかの何も待たない（1 回の `INSERT` だけ）。待ちが一方向なので、行き詰まりは構造的に起きない。
- 実装：`DataSource` の Bean は足さない（足すと Spring Boot の自動構成が業務のデータソースを作らなくなる）。監査の書き込み口が、自分で Hikari のプールを持つ。接続の先と利用者は、業務と同じ（`spring.datasource`）。
- 書き込む処理（設定の読み取りと `INSERT`）は、監査専用の接続で JDBC の取引として行う。照会（監査ログ画面）は、これまでどおり MyBatis と業務のプール。
- `connection-timeout` を 5 秒、`leak-detection-threshold` を 20 秒にする（業務のプール）。待ちの上限を短くして、詰まりを早く見つける。
- 却下した案：同じ取引の NESTED（監査の失敗で業務が止まりうる。NFR-A-21 に反する）、outbox（部品が増える）、接続の数を増やすだけ（根本の解決ではなく、設定の知識に頼る）。

## ステップ

- [x] 1. 失敗するテスト：負荷の計測を、既定の接続の数（10）で流して、失敗が出る（赤の確認）
- [x] 2. 失敗するテスト：監査専用のプールで書かれる（業務のプールが枯れていても、監査の記録が書ける）。記録の失敗で業務を止めない（NFR-A-21）は、既存のテストで守る
- [x] 3. 監査の書き込み口（専用のプール、JDBC）を実装し、`監査の記録係` が使う。設定（`sales.audit.pool-size`、`connection-timeout`、`leak-detection-threshold`）を足す
- [x] 4. 負荷の計測を、既定の接続の数（10）で流して、失敗 0 件。結果を `load_test.md` に書く
- [x] 5. ADR-021 を書く（人の確認を受ける）。`architecture_backend.md`、`non_functional.md`、`test_strategy.md` を直す
- [x] 6. `check postgresTest` と `checkstyleTest pmdTest`、`sonar-local:scan` を流す（T96、T104）

## 承認ゲート

- ADR-021（確認必須）。設定の変更（接続の数、タイムアウト）は、ADR と一緒に確認を受ける。
