---
type: Plan
title: "Bolt 118-1 計画"
description: "G14：本番の PostgreSQL で、EC 注文の状態履歴の件数を数える運用タスク。"
tags: [plan]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-29T06:48:13Z }
---

# Bolt 118-1 計画

G14：本番の PostgreSQL で、EC 注文の状態履歴の件数を数える運用タスク。IT28 の報告書の課題（「本番で状態履歴の件数を数える運用タスクが無い」）の返済。

## 決めたこと

- 運用タスクは Gulp（`operating-script`）。独自の一時スクリプトは作らない。`ops/scripts/db_check.js` に `db:history-count` を足す
- 実行する SQL は `ops/sql/ec_status_history_count.sql` の 1 本（読み取りだけ。H2・PostgreSQL の両方で動く標準の SQL）。テストで、H2 と PostgreSQL に同じファイルを実行し、表を書き換える文を含まないことも確かめる
- 接続は環境変数 `CHECK_DB_URL`（`.env` にだけ書く。表示・ログに出さない）。セッションを読み取り専用にして実行する（DB 側でも書き込みを防ぐ）。`CHECK_DB_DRY=1` で、実行せずに内容だけを見られる
- 手順書 `docs/operation/db_history_count.md`。**本番の DB への接続は確認が必要な操作。本人の承認を得てから実行する（IT29 では実行しない）。** 本番につなぐ経路は、まだ無い（AWS の本番は未構築）

## ステップ

- [x] 計画を書く（この文書）
- [x] テスト（赤）：H2・PostgreSQL で、同じ SQL のファイルが、履歴の件数ごとの注文の数を返す／書き換える文を含まない
- [x] SQL のファイルと Gulp タスクを実装（緑）。未設定・試行の動作を確かめる
- [x] 手順書・運用のインデックス・mkdocs・`.env.example` を更新
- [x] コミット
