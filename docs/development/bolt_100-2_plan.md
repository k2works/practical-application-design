---
type: Plan
title: "Bolt 100-2 計画 - 通知の重複・閾値の排他・日次ジョブの多重実行の防止"
description: "期限の通知と既読の重複を ON CONFLICT DO NOTHING で受け、閾値の変更を行ロックで排他にし、日次ジョブの多重実行を PostgreSQL の advisory lock で 1 本にし、@EnableScheduling を設定クラスへ移す（IT25 レビューの持ち越し）。"
tags: [plan, bolt, it26, expiry-notification]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-25T05:23:28Z }
sources:
  - id: iteration-plan-26
    resource: /development/iteration_plan-26.md
    title: "IT26 Bolt 計画（Bolt 100-2、決定 E12）"
  - id: it25-review
    resource: /review/sales-management_it25_review_20261225.md
    title: "IT25 コードレビュー"
---

# Bolt 100-2 計画 - 通知の重複・閾値の排他・日次ジョブの多重実行の防止

IT26 の計画のタスク 1.3、1.4（決定 E12）。

## 問題

- 通知と既読の追記は、同時に同じ組を書くと、一意制約の違反を `DuplicateKeyException` で受けて `false` にしている。PostgreSQL では、違反した文を実行した取引は中断され、同じ取引の次の文が「取引は中断されています」で失敗する。呼び出し側が取引の中で続けて追記すると、巻き込まれる。
- 閾値の変更は、変更前を読んでから更新する。同時に 2 人が変えると、片方の「変更前」が古いまま変更履歴に残る。
- 日次ジョブは、複数のタスクで動くと、全員が同じ在庫を調べて通知を試みる（一意制約で二重は防げるが、無駄で、監査にも重複して残る）。
- `@EnableScheduling` がジョブのクラスに付いていて、ジョブを無効にすると、ほかのスケジュールも止まる。

## 設計の要点

- 通知・既読の追記は、PostgreSQL では `ON CONFLICT DO NOTHING`（0 行を返す）。H2 は、これまでの `NOT EXISTS` の文を `databaseId="h2"` で残す（提案の反応と同じ型）。`DuplicateKeyException` の受けは外す。
- 閾値の変更は、変更前を読むときに、設定の行を `FOR UPDATE` で押さえる。
- 日次ジョブの確認は、1 つの取引にし、先頭で `pg_try_advisory_xact_lock` を取る。取れなければ何もせず、0 件を返す（別のタスクが調べている）。H2 では常に取れる。
- `@EnableScheduling` は、`日次ジョブの設定`（ルートの設定クラス）へ移す。
- **手動の流し直しの口は、この Bolt では足さない（決定 E12 の保留）。** 確認は冪等なので、再起動か、cron の設定を変えて流せる。画面の操作を足すと、認可（操作表）の追加になり、承認ゲートに当たるため、承認のときに要否を決める。

## ステップ

- [x] 1. 失敗するテスト：同時に同じ通知・既読を追記した側が、同じ取引で続けて追記できる（PostgreSQL）
- [x] 2. 通知・既読の追記を `ON CONFLICT DO NOTHING` にする
- [x] 3. 失敗するテスト：閾値の設定の行を押さえている間、別の取引の閾値の読み取り（押さえる版）は待つ
- [x] 4. 閾値の変更で、行を `FOR UPDATE` で押さえる
- [x] 5. 失敗するテスト：日次ジョブの排他は、取引の間だけ 1 つに限り、取引が終われば取り直せる
- [x] 6. 日次ジョブの排他（advisory lock）を実装し、期限の確認の先頭で取る。`@EnableScheduling` を設定クラスへ移す
- [ ] 7. `check postgresTest` と `sonar-local:scan` を流す。ADR-019 と設計書に反映する
