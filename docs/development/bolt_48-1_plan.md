---
type: Plan
title: "Bolt 48-1 ステップ計画 - 追記の同時送信を両方成功にする"
description: "IT8 の Bolt 48-1。同じ追記要求 ID の同時送信が業務エラーにならず、両方成功して反応が 1 行だけ増えるようにする。"
tags: [plan, bolt]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-16T13:33:23Z }
sources:
  - id: iteration-plan-8
    resource: /development/iteration_plan-8.md
    title: "IT8 Bolt 計画"
  - id: review
    resource: /review/sales-management_it7_review_20261217.md
    title: "IT7 コードレビュー"
---

# Bolt 48-1 ステップ計画 - 追記の同時送信を両方成功にする

## ゴール

同じ追記要求 ID を同時に 2 回送っても、2 回とも成功し、反応は 1 行だけ増え、監査の記録も 1 件だけにする（T31）。

| 項目 | 内容 |
| :--- | :--- |
| 確認 | まとめて（goal の実行中のため、IT8 の承認は最後にまとめて受ける）。スキーマの変更はない |
| 原因 | 確認（追記済みか）と挿入の間に、もう一方が挿入すると、一意制約違反が「ほかの端末が同時に追記しました」の業務エラーになる。PostgreSQL は違反でトランザクションが中断するため、その場で確認し直せない |
| 方針 | 挿入を `ON CONFLICT ("追記要求ID") DO NOTHING` にし、挿入できた行数を返す。0 行なら追記済みとして、何もせず（監査も書かず）成功で返す。反応連番の競合（別の要求どうし）は、これまでどおり業務エラー |
| 範囲外 | 別の要求 ID どうしの同時追記（連番の競合）の見え方 |

## ステップ

- [x] 1. テスト（赤）：PostgreSQL の同時送信のテストを「2 回とも成功」「反応 2 行（最初＋追記 1）」「追記の監査 1 件」に強める
- [x] 2. Mapper の INSERT に `ON CONFLICT DO NOTHING` を足し、行数を返す。H2 でも動くことを確かめる
- [x] 3. データソースとリポジトリ：`反応を追記する` が追記できたかを返す。追記要求 ID のない最初の反応は従来どおり
- [x] 4. アプリケーション：追記できなかったら、監査を書かずに成功で返す
- [x] 5. ゲート（check、e2eTest、postgresTest、guidedTour）と Sonar
- [x] 6. マニュアル・付録 B の確認（T33）：「同時に追記しました」の記述が、要求 ID の再送に当てはまらないことを直す

## 完了の確認

- 同時送信で両方成功し、反応が 1 行増え、監査が 1 件。
- 既存のテストがすべて通る。

## 結果

- 追記の INSERT を `ON CONFLICT ("追記要求ID") DO NOTHING` にし、挿入した行数を返すようにした。0 行なら追記済みとして、監査も書かずに成功で返す。不要になった「追記済みか」の確認（リポジトリ・Mapper）は消した。
- H2 は `ON CONFLICT` を解釈できないため、MyBatis の databaseId（postgresql／h2）で SQL を書き分けた。DB の種類を教える設定クラス `データベースの種類の設定` を新しく足した（ルートのパッケージ。`shared` は ArchUnit でドメイン扱いのため置けなかった）。H2 は開発用で同時送信がないので `NOT EXISTS` で足りる。
- PostgreSQL の同時送信テストは「2 回とも成功・反応 2 行・監査 1 件」。赤を 3 回確認してから実装した。
- ゲート（check、e2eTest、postgresTest、guidedTour）と Sonar の Quality Gate は PASS。
- 付録 B Q4-1 に、二重送信ではこのメッセージが出ないことを足した。
