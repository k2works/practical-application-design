---
type: Plan
title: "Bolt 1-2-1 ステップ計画 - 製品の登録"
description: "単位と品目の表、製品コードの採番、製品の登録と一覧の画面を作る手順。承認の対象となる SQL の案を含む。"
tags: [development, bolt, ai-dlc, database, master]
status: draft
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画 - ウォーキングスケルトン"
  - id: user-story
    resource: /requirements/user_story.md
    title: "ユーザーストーリー"
  - id: data-model
    resource: /design/data-model.md
    title: "データモデル設計"
  - id: ui-design
    resource: /design/ui_design.md
    title: "UI 設計"
generated: { by: claude-code/2.1.352, at: 2026-12-25T08:18:34Z }
---

# Bolt 1-2-1 ステップ計画 - 製品の登録

**承認待ちです。** 承認をいただくまで、実装しません。

## ゴール

製品名、製品区分、材質を入れて製品を登録でき、`PROD-0001` の形の製品コードが付く。製品名が空のときは登録できず、理由が画面に出る。

| 項目 | 内容 |
| :--- | :--- |
| 時間 | 1 枠（半日） |
| ゲート | 密（終わりに人が確認する） |
| 承認が必要な操作 | スキーマ、新規ファイル |

ライブラリは足しません。

## 範囲

US-01 の受入条件を、次のように分けます。

| 受入条件 | この Bolt | 後の Bolt |
| :--- | :--- | :--- |
| 製品名、製品区分、材質を入れて登録でき、製品コードが採番される | 作る | — |
| 製品区分を選べる | 作る | — |
| 製品名が空なら登録できず、理由が表示される | 作る | — |
| 受注登録と在庫一覧に表示される | 登録した製品の一覧だけ | 受注登録は 1-2-2、在庫一覧は US-27 の Bolt |
| 参照されている製品は削除できず、無効化できる | 削除は、DB の権限で常に断る | 無効化と、内容の変更は 3-1 |

次のものも含めません。

- 標準工程、使用金型、基準日程（1-3-1 で最小限、3-2 で画面）
- 変更履歴の自動記録（1-3-1）、業務の監査ログ（1-3-2）
- 役割による制限（2-3）。それまでは、ログインした人なら誰でも登録できます。

## スキーマ（承認の対象）

足す表は 2 つです。どちらも `[no-delete]` の印を付け、アプリケーションから削除できなくします。

- `品目区分` は、設計のとおり 7 つの値を作り、Phase 1 では「製品」だけを使います。
- 製品には、製品区分と材質が必ず要ることを、制約でも守ります。
- 使い捨ての PostgreSQL 18 で、作成、制約、権限を確かめました。

### 表の SQL の案

```sql
-- 単位と品目。Phase 1 の品目は製品だけ。

CREATE TYPE "品目区分" AS ENUM ('製品', '半製品', '中間品', '部品', '材料', '原料', '資材');
CREATE TYPE "製品区分" AS ENUM ('プレス加工製品', '板金加工製品');

CREATE TABLE "単位マスタ" (
    "単位コード" VARCHAR(10) PRIMARY KEY,
    "単位記号" VARCHAR(10) NOT NULL,
    "単位名" VARCHAR(50) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "単位マスタ" IS '数量の単位 [no-delete]';
COMMENT ON COLUMN "単位マスタ"."単位コード" IS '単位の識別子';
COMMENT ON COLUMN "単位マスタ"."単位記号" IS '画面と帳票に出す表記';
COMMENT ON COLUMN "単位マスタ"."単位名" IS '名称';
COMMENT ON COLUMN "単位マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "単位マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "単位マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "単位マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "品目マスタ" (
    "ID" SERIAL PRIMARY KEY,
    "品目コード" VARCHAR(20) NOT NULL,
    "品名" VARCHAR(100) NOT NULL,
    "品名カナ" VARCHAR(100),
    "品目区分" "品目区分" NOT NULL,
    "製品区分" "製品区分",
    "材質" VARCHAR(50),
    "価格帯" VARCHAR(50),
    "単位コード" VARCHAR(10) NOT NULL,
    "適用停止日" DATE,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_品目_品目コード" UNIQUE ("品目コード"),
    CONSTRAINT "FK_品目_単位" FOREIGN KEY ("単位コード") REFERENCES "単位マスタ" ("単位コード"),
    CONSTRAINT "CK_品目_品名" CHECK (btrim("品名") <> ''),
    CONSTRAINT "CK_品目_製品区分" CHECK (("品目区分" = '製品') = ("製品区分" IS NOT NULL)),
    CONSTRAINT "CK_品目_製品の材質" CHECK ("品目区分" <> '製品' OR "材質" IS NOT NULL)
);
CREATE INDEX "IDX_品目_品目区分" ON "品目マスタ" ("品目区分");
COMMENT ON TABLE "品目マスタ" IS '品目。Phase 1 は製品だけ [no-delete]';
COMMENT ON COLUMN "品目マスタ"."ID" IS '連番';
COMMENT ON COLUMN "品目マスタ"."品目コード" IS '製品は PROD- と 4 桁の連番';
COMMENT ON COLUMN "品目マスタ"."品名" IS '製品名';
COMMENT ON COLUMN "品目マスタ"."品名カナ" IS '製品名の読み';
COMMENT ON COLUMN "品目マスタ"."品目区分" IS 'Phase 1 は製品だけを使う';
COMMENT ON COLUMN "品目マスタ"."製品区分" IS '製品だけが持つ';
COMMENT ON COLUMN "品目マスタ"."材質" IS '製品では必須';
COMMENT ON COLUMN "品目マスタ"."価格帯" IS '任意の文字列';
COMMENT ON COLUMN "品目マスタ"."単位コード" IS '数量の単位';
COMMENT ON COLUMN "品目マスタ"."適用停止日" IS '新しく使えなくなる日';
COMMENT ON COLUMN "品目マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "品目マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "品目マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "品目マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "品目マスタ"."更新者" IS '最終更新した利用者のログイン ID';
```

### 初期データの SQL の案

```sql
-- 製品の単位と、製品コードの採番。

INSERT INTO "単位マスタ" ("単位コード", "単位記号", "単位名", "作成者", "更新者") VALUES
    ('PCS', '個', '個', 'system', 'system');

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('ITEM', '品目コード（製品）', 'PROD', 'SEQUENTIAL', 4, 'system', 'system');
```

## 作り方（承認の対象）

| 項目 | 内容 |
| :--- | :--- |
| 画面 | `GET /masters/products`（一覧）、`GET /masters/products/new`（入力）、`POST /masters/products`（登録）。登録の後は一覧へ移り、付いた製品コードを示す |
| 入力の誤り | 同じ画面に理由を出し、入力は残す |
| 選べる製品区分 | ドメインの列挙型が返す |
| 遮断の一覧 | 上の 3 つを「ログインしていれば使える」に足す。ホームに「製品」へのリンクを足す |
| 業務ルールの違反 | 事例 1 と同じく、`shared` の `業務ルール違反` が、利用者に見せる文を持つ |
| 記録の「誰が」 | 事例 1 と同じく、`shared` の `操作者の提供` を `identity` が実装する |
| 採番 | `shared` の `採番` を `master` が実装する。受注番号なども同じ部品を使う |

採番は、番号を 1 つ進めて受け取る処理を、1 つの SQL で行います。使い捨ての DB で 4 つの接続から同時に 100 回発番し、重複がないことを確かめました。登録に失敗したときは、番号も一緒に戻ります。

```sql
INSERT INTO "採番履歴データ" ("採番コード", "採番年月", "最終番号", "作成者", "更新者")
VALUES ('ITEM', '-', 1, 'admin', 'admin')
ON CONFLICT ("採番コード", "採番年月") DO UPDATE
    SET "最終番号" = "採番履歴データ"."最終番号" + 1, "更新者" = EXCLUDED."更新者",
        "更新日時" = CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo'
RETURNING "最終番号";
```

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [ ] 1. 表
  - [ ] 1.1 制約と権限のテストを書き、失敗を確認する
  - [ ] 1.2 マイグレーションを足し、成功させる ※スキーマ
- [ ] 2. 製品
  - [ ] 2.1 製品名、材質、製品区分のテストを書き、失敗を確認する
  - [ ] 2.2 ドメインと `業務ルール違反` を作る
- [ ] 3. 採番と保存
  - [ ] 3.1 採番（形、同時の発番、失敗したときの戻り）と、製品の保存と復元のテストを書き、失敗を確認する
  - [ ] 3.2 採番、操作者の提供、製品の永続化、登録のサービスを作る
- [ ] 4. 画面
  - [ ] 4.1 画面のテスト（表示、登録、誤りの理由、入力が残ること、未ログインの遮断）を書き、失敗を確認する
  - [ ] 4.2 登録と一覧の画面を作る
  - [ ] 4.3 デモ項目の「登録している」のステップ定義を足す。`@wip` は、一周が通る 1-6-2 まで外さない
- [ ] 5. 検査、CI、結果の記録

## 完了の判定

- [ ] 製品名が空、または空白だけなら登録できず、理由が出る
- [ ] 登録した製品に `PROD-0001` の形のコードが付き、一覧に出る
- [ ] 同時に登録しても、製品コードが重複しない
- [ ] アプリケーション用の DB 利用者は、品目を削除できない
- [ ] `check`、`e2eTest`、SonarQube、CI が成功する

## 判断してほしい点

| # | 内容 | 提案 | 理由 |
| :--- | :--- | :--- | :--- |
| 1 | デモ項目の読み合わせ（1/4 まで）の前に、着手してよいか | 着手し、読み合わせは 1-2-2 の前までに済ませる | IT1 の計画では、読み合わせを 1-2-1 の前提にしている。ただし、デモ項目が変わっても、製品の登録への影響は小さい |
| 2 | 材質 | 必須。50 文字以内の自由な文字列 | 受入条件が入力を求めている。選択肢の一覧は、要件にない |
| 3 | 価格帯 | 任意。50 文字以内の自由な文字列 | ストーリーの本文にあるが、受入条件にはない |
| 4 | 同じ製品名の登録 | 断らない | 材質や顧客の違いで、同じ名前の製品がありうる。区別は製品コードで行う |

## AI の仮定

| 仮定 | 違う場合の影響 |
| :--- | :--- |
| 製品の単位はすべて「個」で、画面では選ばせない | 入力欄を 1 つ足す |
| 製品名の読み（`品名カナ`）は列だけを作り、画面では入力しない | 入力欄を 1 つ足す |
| 社内の既存の製品コードは使わず、新しく採番する | コードの形と、採番の作りを変える |

## リスク

| リスク | 対策 |
| :--- | :--- |
| 採番の行を取り合い、登録が順番待ちになる | 採番は登録の処理の中で短く終える。製品の登録は同時に多く起きない |
| 変更履歴を記録する前に、製品を登録できてしまう | どの環境にも配備していない。1-3-1 で自動の記録を足してから配備する |
