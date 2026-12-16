---
type: Plan
title: "Bolt 41-1 ステップ計画 - 監査ログの照会（API）"
description: "IT6 の Bolt 41-1。期間・利用者・操作・対象で監査ログを絞り込み、CSV で出力する API とドメインを作る（US-26）。"
tags: [plan, bolt]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-16T09:46:27Z }
sources:
  - id: iteration-plan-6
    resource: /development/iteration_plan-6.md
    title: "IT6 Bolt 計画"
  - id: user-story
    resource: /requirements/user_story.md
    title: "ユーザーストーリー"
verified:
  - { by: human:k2works, at: 2026-12-16T10:39:26Z }
---

# Bolt 41-1 ステップ計画 - 監査ログの照会（API）

## ゴール

専務（管理者）が、期間・利用者・操作・対象で監査ログを絞り込んで一覧でき、CSV で出力できる。管理者以外は使えない。個人情報は出ない。

| 項目 | 内容 |
| :--- | :--- |
| 確認 | まとめて（goal の実行中のため、IT6 の承認は最後にまとめて受ける）。新規ファイルは `security` の照会（domain・application・presentation）と、CSV の共通部品 |
| US-26 の受入条件 | (1) 期間・利用者・操作種別・対象で絞り込んで一覧表示できる、(2) 管理者権限のみ照会できる、(3) 一覧を CSV で出力できる |
| API | `GET /api/v1/audit-logs`（JSON）、`GET /api/v1/audit-logs/export.csv`（UTF-8・BOM 付き）。条件は `from`・`to`（必須。yyyy-MM-dd）、`user`、`action`、`table`、`recordId`（どれも任意） |
| 規則 | 期間は開始が終了以前、366 日まで。一覧は新しい順に最大 1000 件で、超えたら「上限に達した」を返す。条件が正しくなければ 422 |
| 認可 | `/api/v1/audit-logs/**` を `監査ログの参照`（管理者だけ）に結びつける。権限のない要求は 403 で、拒否の記録が残る |
| 監査 | 照会と CSV の出力は、閲覧として監査に残す。備考には条件の件数などを書かず、「監査ログを表示」「監査ログを CSV で出力」だけを書く |
| CSV | 式として読まれる先頭文字（= + - @）の無害化、引用符の扱いを、売上の CSV と共通の部品にまとめる |
| 範囲外 | 画面（41-2）。監査対象の設定の変更の画面 |

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. 計画を書く
- [x] 2. 絞り込みの値オブジェクト（期間・366 日・開始と終了の順）と、結果の型（上限）を、単体テストから作る
- [x] 3. CSV の共通部品を `shared` に切り出し、売上の CSV を使い替える（既存テストが保護する）
- [x] 4. リポジトリの絞り込み（MyBatis）と PostgreSQL のテスト（条件の組み合わせ、期間の端、上限）
- [x] 5. 照会（application）と、API・CSV・権限・拒否の記録のテスト
- [x] 6. ゲート（`check`・`e2eTest`・`postgresTest`・`guidedTour`）、Sonar、OKF、コミット

## 結果（2026-12-16）

| 受入条件 | 対応するテスト | 判定 |
| :--- | :--- | :--- |
| 期間・利用者・操作種別・対象で絞り込んで一覧表示できる | 監査の絞り込みTest（期間の規則 7 件）、監査ログの一覧Test（上限）、PostgresAuditQueryTest（条件の組み合わせ、期間の端、読み出した値、1000 件の上限）、監査ログAPITest（絞り込み、空欄、422） | 対応あり |
| 管理者権限のみ照会できる | 認可Test（全役割 × `/api/v1/audit-logs` と `export.csv` の 2 本を追加。管理者以外は 403） | 対応あり |
| 一覧を CSV で出力できる | 監査ログAPITest（BOM・見出し・並び・式の無害化・引用符・ファイル名・Content-Type） | 対応あり |
| （照会そのものも監査に残る。備考に条件や個人情報を書かない） | 監査ログAPITest（表示と CSV の出力、備考は固定の文言） | 追加の確認 |

### 作ったもの

- `security/domain`：`監査の絞り込み`（期間は必須で 366 日まで、空欄は指定なし）、`監査ログの一覧`（新しい順、最大 1000 件、上限に達したか）、`監査記録リポジトリ.絞り込む`
- `security/datasource`：絞り込みの SQL（`監査ログデータ` は security の表）、`監査記録の行`
- `security/application`：`監査ログの照会`（表示・CSV の出力。閲覧として監査に残す）
- `security/presentation`：`監査ログAPI`（JSON と CSV）、`監査の絞り込みの指定`、`監査ログの応答`、`監査ログのCSV`、`監査の業務ルール違反の応答`（422）、`画面の権限` の表に `/api/v1/audit-logs/**`
- `shared/CSVの文字`（値オブジェクト）：CSV の文字の無害化・引用符・BOM・改行を、売上の CSV と共通にした（`CSVの文字Test` を追加。売上の CSV の既存テストが保護した。`shared` の型は役割の注釈が要るため、ユーティリティではなく値オブジェクトにした）

### 気づいたこと

- 日時の文字は、`LocalDateTime.toString()` だと秒が 0 のとき秒を省くので、秒まで書く形に揃えた（画面・API・CSV で同じ）。
- 件数の上限は、持っている記録の数から導く（コレクションオブジェクトは、ほかの変数を持たない規則）。
- 業務ルール違反の応答を返す advice が、売上・提案・店頭販売に続いて 4 つ目になった。42-1 で共通にまとめる（IT5 レビューの指摘 10）。

### ゲート

`check`・`e2eTest`・`postgresTest`・`guidedTour` が成功（テスト 776 件ほか）。SonarQube の Quality Gate は PASS。
