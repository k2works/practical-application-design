---
type: Plan
title: "Bolt 1-1-4 ステップ計画 - 利用者の表とログイン"
description: "部門・担当者・利用者・監査ログの表と、ID とパスワードによるログインを作る手順。承認の対象となる SQL の案と、認証の方式の案を含む。"
tags: [development, bolt, ai-dlc, database, security]
status: draft
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画 - ウォーキングスケルトン"
  - id: data-model
    resource: /design/data-model.md
    title: "データモデル設計"
  - id: non-functional
    resource: /design/non_functional.md
    title: "非機能要件"
  - id: architecture-frontend
    resource: /design/architecture_frontend.md
    title: "フロントエンドアーキテクチャ"
generated: { by: claude-code/2.1.352, at: 2026-12-25T07:54:49Z }
---

# Bolt 1-1-4 ステップ計画 - 利用者の表とログイン

**承認待ちです。** 承認をいただくまで、実装しません。

## ゴール

ログインしないと、稼働の確認とログインの画面のほかは使えない。最初の管理者がログインでき、成功と失敗が監査ログに残る。

| Bolt | 内容 | 時間 |
| :--- | :--- | :--- |
| 1-1-4-1 | 表、初期データ、初期パスワードの設定 | 1 枠（半日） |
| 1-1-4-2 | ログイン、遮断、画面、監査ログ | 1 枠（半日） |

元は 1 枠でしたが、半日に収まらないので 2 つに分けました。事例 1 も、表とログインを別の Bolt にしています。IT1 の枠は 1 つ増えますが、どちらも年内に入るので、年明けの日程は変わりません。

| 項目 | 内容 |
| :--- | :--- |
| ゲート | 密（2 つの Bolt の終わりに、それぞれ人が確認する） |
| 承認が必要な操作 | スキーマ、認証、ライブラリの追加 |

## 範囲

| 含める | 含めない（担当の Bolt） |
| :--- | :--- |
| ID とパスワードでのログイン、ログアウト、停止した利用者の拒否（US-36） | 5 回失敗のロック、初回のパスワード設定、共用端末の有効期間（2-1） |
| ログインの成功と失敗の監査ログ | 業務の操作の監査ログ（1-3-2 から） |
| 未ログインの遮断、CSRF、セッション、応答のヘッダー | 役割による制限と役割別のメニュー（2-3） |
| ログインの画面と、空のホーム | 利用者の登録（2-2）、Bootstrap での作り込み |
| 部門・担当者・利用者・利用者役割・監査ログの表 | 役割操作権限の表（2-3）、担当者の初期データ（1-4-1） |

ロックがない間、総当たりを防げません。**2-1 が終わるまで、どの環境にも配備しません。**

## スキーマ（承認の対象）

| 表 | 印 | アプリケーションの権限 |
| :--- | :--- | :--- |
| 部門マスタ、利用者役割 | なし | すべて（SELECT、INSERT、UPDATE、DELETE） |
| 担当者マスタ、利用者マスタ | `[no-delete]` | DELETE を外す |
| 監査ログデータ | `[append-only]` | SELECT、INSERT だけ |

### 表の SQL の案

ファイル名は `V<作成日時>__create_user.sql` です。実装したらファイルを正とし、この節はリンクに置き換えます。

```sql
-- 部門、担当者、利用者、監査ログ。

CREATE TYPE "役割" AS ENUM ('営業', '生産管理課', '製造課', '品質管理課', '社長', '管理者');
CREATE TYPE "利用者状態" AS ENUM ('有効', '停止');
CREATE TYPE "監査操作" AS ENUM
    ('ログイン成功', 'ログイン失敗', '拒否', '登録', '更新', '確定', '訂正', '取消', '権限変更');

CREATE TABLE "部門マスタ" (
    "部門コード" VARCHAR(20) PRIMARY KEY,
    "部門名" VARCHAR(100) NOT NULL,
    "部門パス" VARCHAR(500) NOT NULL,
    "最下層区分" BOOLEAN DEFAULT TRUE NOT NULL,
    "有効開始日" DATE NOT NULL,
    "有効終了日" DATE,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "CK_部門_有効期間" CHECK ("有効終了日" IS NULL OR "有効終了日" >= "有効開始日")
);
COMMENT ON TABLE "部門マスタ" IS '部門';
COMMENT ON COLUMN "部門マスタ"."部門コード" IS '3 桁の数字';
COMMENT ON COLUMN "部門マスタ"."部門名" IS '部門名';
COMMENT ON COLUMN "部門マスタ"."部門パス" IS '上位からの部門コード。階層がない部門は、部門コードだけ';
COMMENT ON COLUMN "部門マスタ"."最下層区分" IS '下位の部門がないか';
COMMENT ON COLUMN "部門マスタ"."有効開始日" IS '有効になる日';
COMMENT ON COLUMN "部門マスタ"."有効終了日" IS '無効になる日。期限がなければ NULL';
COMMENT ON COLUMN "部門マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "部門マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "部門マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "部門マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "担当者マスタ" (
    "担当者コード" VARCHAR(20) PRIMARY KEY,
    "担当者名" VARCHAR(100) NOT NULL,
    "部門コード" VARCHAR(20) NOT NULL,
    "メールアドレス" VARCHAR(200),
    "電話番号" VARCHAR(20),
    "適用停止日" DATE,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_担当者_部門" FOREIGN KEY ("部門コード") REFERENCES "部門マスタ" ("部門コード")
);
CREATE INDEX "IDX_担当者_部門コード" ON "担当者マスタ" ("部門コード");
COMMENT ON TABLE "担当者マスタ" IS '実績の担当者 [no-delete]';
COMMENT ON COLUMN "担当者マスタ"."担当者コード" IS 'WK- と 3 桁の連番';
COMMENT ON COLUMN "担当者マスタ"."担当者名" IS '氏名';
COMMENT ON COLUMN "担当者マスタ"."部門コード" IS '所属の部門';
COMMENT ON COLUMN "担当者マスタ"."メールアドレス" IS '連絡先';
COMMENT ON COLUMN "担当者マスタ"."電話番号" IS '連絡先';
COMMENT ON COLUMN "担当者マスタ"."適用停止日" IS '退職や異動で選べなくなる日';
COMMENT ON COLUMN "担当者マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "担当者マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "担当者マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "担当者マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "担当者マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "利用者マスタ" (
    "利用者ID" SERIAL PRIMARY KEY,
    "ログインID" VARCHAR(50) NOT NULL,
    "利用者名" VARCHAR(100) NOT NULL,
    "部門コード" VARCHAR(20) NOT NULL,
    "担当者コード" VARCHAR(20),
    "パスワードハッシュ" VARCHAR(200) NOT NULL,
    "共用端末" BOOLEAN DEFAULT FALSE NOT NULL,
    "利用者状態" "利用者状態" DEFAULT '有効' NOT NULL,
    "停止日時" TIMESTAMP,
    "連続失敗回数" INTEGER DEFAULT 0 NOT NULL,
    "ロック日時" TIMESTAMP,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_利用者_部門" FOREIGN KEY ("部門コード") REFERENCES "部門マスタ" ("部門コード"),
    CONSTRAINT "FK_利用者_担当者" FOREIGN KEY ("担当者コード") REFERENCES "担当者マスタ" ("担当者コード"),
    CONSTRAINT "UK_利用者_ログインID" UNIQUE ("ログインID"),
    CONSTRAINT "CK_利用者_ログインID" CHECK ("ログインID" ~ '^[a-z0-9._-]+$'),
    CONSTRAINT "CK_利用者_停止日時" CHECK (("利用者状態" = '停止') = ("停止日時" IS NOT NULL)),
    CONSTRAINT "CK_利用者_連続失敗回数" CHECK ("連続失敗回数" >= 0)
);
COMMENT ON TABLE "利用者マスタ" IS 'ログインする利用者 [no-delete]';
COMMENT ON COLUMN "利用者マスタ"."利用者ID" IS '連番';
COMMENT ON COLUMN "利用者マスタ"."ログインID" IS 'ログインに使う ID。英小文字、数字、記号（. _ -）';
COMMENT ON COLUMN "利用者マスタ"."利用者名" IS '氏名。共用利用者は「製造課共用」など';
COMMENT ON COLUMN "利用者マスタ"."部門コード" IS '所属の部門';
COMMENT ON COLUMN "利用者マスタ"."担当者コード" IS '担当者。結ばない利用者は NULL';
COMMENT ON COLUMN "利用者マスタ"."パスワードハッシュ" IS 'パスワードのハッシュ。! は未設定で、ログインできない';
COMMENT ON COLUMN "利用者マスタ"."共用端末" IS '現場の共用端末で使う利用者か';
COMMENT ON COLUMN "利用者マスタ"."利用者状態" IS '有効か停止か';
COMMENT ON COLUMN "利用者マスタ"."停止日時" IS '停止した日時';
COMMENT ON COLUMN "利用者マスタ"."連続失敗回数" IS 'ログインに続けて失敗した回数';
COMMENT ON COLUMN "利用者マスタ"."ロック日時" IS 'ロックした日時';
COMMENT ON COLUMN "利用者マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "利用者マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "利用者マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "利用者マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "利用者マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "利用者役割" (
    "利用者ID" INTEGER NOT NULL,
    "役割" "役割" NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "PK_利用者役割" PRIMARY KEY ("利用者ID", "役割"),
    CONSTRAINT "FK_利用者役割_利用者" FOREIGN KEY ("利用者ID") REFERENCES "利用者マスタ" ("利用者ID")
);
COMMENT ON TABLE "利用者役割" IS '利用者に割り当てた役割';
COMMENT ON COLUMN "利用者役割"."利用者ID" IS '利用者';
COMMENT ON COLUMN "利用者役割"."役割" IS '役割';
COMMENT ON COLUMN "利用者役割"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "利用者役割"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "利用者役割"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "利用者役割"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "監査ログデータ" (
    "ID" SERIAL PRIMARY KEY,
    "利用者ID" INTEGER,
    "ログインID" VARCHAR(50) NOT NULL,
    "操作" "監査操作" NOT NULL,
    "結果" VARCHAR(10) NOT NULL,
    "テーブル名" VARCHAR(100) NOT NULL,
    "レコードID" VARCHAR(100) NOT NULL,
    "操作日時" TIMESTAMP NOT NULL,
    "備考" TEXT,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_監査ログ_利用者" FOREIGN KEY ("利用者ID") REFERENCES "利用者マスタ" ("利用者ID"),
    CONSTRAINT "CK_監査ログ_結果" CHECK ("結果" IN ('成功', '失敗'))
);
CREATE INDEX "IDX_監査ログ_操作日時" ON "監査ログデータ" ("操作日時" DESC);
CREATE INDEX "IDX_監査ログ_対象" ON "監査ログデータ" ("テーブル名", "レコードID");
COMMENT ON TABLE "監査ログデータ" IS '認証と、記録すべき操作の記録 [append-only]';
COMMENT ON COLUMN "監査ログデータ"."ID" IS '連番';
COMMENT ON COLUMN "監査ログデータ"."利用者ID" IS '利用者。存在しないログイン ID での失敗は NULL';
COMMENT ON COLUMN "監査ログデータ"."ログインID" IS '操作した、しようとしたログイン ID';
COMMENT ON COLUMN "監査ログデータ"."操作" IS '操作の種類';
COMMENT ON COLUMN "監査ログデータ"."結果" IS '成功か失敗か';
COMMENT ON COLUMN "監査ログデータ"."テーブル名" IS '対象の表';
COMMENT ON COLUMN "監査ログデータ"."レコードID" IS '対象の行';
COMMENT ON COLUMN "監査ログデータ"."操作日時" IS '操作した日時（日本時間）';
COMMENT ON COLUMN "監査ログデータ"."備考" IS '失敗の理由、件数など';
COMMENT ON COLUMN "監査ログデータ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "監査ログデータ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "監査ログデータ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "監査ログデータ"."更新者" IS '最終更新した利用者のログイン ID';
```

### 初期データの SQL の案

ファイル名は `V<作成日時>__insert_user.sql` です。

```sql
-- 部門と、最初の管理者。パスワードは入れない（! は未設定で、ログインできない）。

INSERT INTO "部門マスタ" ("部門コード", "部門名", "部門パス", "有効開始日", "作成者", "更新者") VALUES
    ('100', '生産管理課', '100', DATE '2027-01-01', 'system', 'system'),
    ('110', '資材課', '110', DATE '2027-01-01', 'system', 'system'),
    ('200', 'プレス加工課', '200', DATE '2027-01-01', 'system', 'system'),
    ('210', '製品仕上課', '210', DATE '2027-01-01', 'system', 'system'),
    ('220', '板金加工課', '220', DATE '2027-01-01', 'system', 'system'),
    ('300', '設計課', '300', DATE '2027-01-01', 'system', 'system'),
    ('310', '金型製作課', '310', DATE '2027-01-01', 'system', 'system'),
    ('400', '品質管理課', '400', DATE '2027-01-01', 'system', 'system'),
    ('500', '営業', '500', DATE '2027-01-01', 'system', 'system'),
    ('900', '社長', '900', DATE '2027-01-01', 'system', 'system');

INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "作成者", "更新者") VALUES
    ('admin', '管理者', '100', '!', 'system', 'system');

INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
    SELECT "利用者ID", '管理者', 'system', 'system' FROM "利用者マスタ" WHERE "ログインID" = 'admin';
```

使い捨ての PostgreSQL 18 で、次のことを確かめました。

- 表の作成、初期データ、権限の付与が成功する。
- 大文字を含むログイン ID、同じログイン ID、停止日時のない停止は、登録できない。
- アプリケーション用の利用者で、利用者と担当者の DELETE、監査ログの UPDATE と DELETE が拒否される。

## 認証の方式（承認の対象）

| 項目 | 内容 |
| :--- | :--- |
| ライブラリ | Spring Security、Thymeleaf と、それぞれのテスト用の starter（版は Spring Boot に従う） |
| 方式 | フォームログイン。「ログインできる利用者か」はドメインが判断し、仕組みは Spring Security に任せる |
| パスワードの保存 | bcrypt（ソルト付き）。方式の名前を付けて保存し、後で変えられるようにする |
| 初期パスワード | 起動時に、環境変数 `PRODMGMT_INITIAL_PASSWORD_ADMIN` の値を、未設定の管理者にだけ設定する。8 文字未満は拒否する。値がなければ、ログインできないままにして、警告をログに出す |
| 公開する URL | `/login`、`/css/**`、`/actuator/health` だけ |
| それ以外の URL | ログインが必要。**一覧に載せていない URL は、ログインしていても拒否する**。画面を足す Bolt で、一覧に 1 行ずつ足す |
| 未ログインのとき | 画面は `/login` へ移す。`/api/**` は 401 を返す |
| 失敗の表示 | 理由（ID がない、パスワード違い、停止）を区別せず、同じ文を出す。監査ログの備考には理由を残す |
| CSRF | 更新はすべてトークンが必要。フォームに自動で埋め込む |
| セッション | サーバーのメモリに持つ。ログインで ID を変える。無操作 30 分で切れる |
| Cookie | `HttpOnly`、`SameSite=Lax`、`Secure`。手元の起動だけ `Secure` を外す |
| 応答のヘッダー | CSP（自サーバーのスクリプトとスタイルだけ、埋め込みの禁止）、保存の禁止 |
| 監査ログ | ログインの処理とは別のトランザクションで書く。書けなくてもログインは止めず、アプリケーションのログに残す |

セッションをメモリに持つので、配備や再起動のたびに、全員がログインし直します。1 台で動かす構成では、これで足ります。

手元で画面を見られるように、`./gradlew bootTestRun` を用意します。使い捨ての PostgreSQL を起動し、手元専用の固定のパスワードで管理者がログインできます。本番の jar には入りません。

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

### 1-1-4-1 表と初期パスワード

- [ ] 1. 表
  - [ ] 1.1 印の一覧と、制約の違反のテストを足し、失敗を確かめる（Red）
  - [ ] 1.2 マイグレーションを置き、成功させる（Green）
- [ ] 2. 利用者と初期パスワード
  - [ ] 2.1 ドメイン（ログイン ID、パスワード、利用者、役割）をテストから作る
  - [ ] 2.2 利用者のリポジトリを、PostgreSQL の結合テストから作る
  - [ ] 2.3 未設定のときだけ設定する、8 文字未満は拒否する、値がログに出ない、のテストから、起動時の設定を作る
- [ ] 3. 検査、SchemaSpy、結果の記録

### 1-1-4-2 ログイン

- [ ] 4. 認証と遮断
  - [ ] 4.1 正しいパスワードで入れる、違うパスワード・停止した利用者・未設定の利用者は入れない、のテストから作る
  - [ ] 4.2 未ログインは画面が `/login` へ移り、API は 401、トークンのない更新と一覧にない URL は 403、のテストから作る
- [ ] 5. 監査ログ
  - [ ] 5.1 成功、失敗、存在しない ID の記録を、テストから作る
  - [ ] 5.2 監査ログに書けなくてもログインできることを、テストで確かめる
- [ ] 6. 画面
  - [ ] 6.1 ログインの画面と、利用者名とログアウトだけのホームを作る
  - [ ] 6.2 「ログインしないと使えない」のシナリオから `@wip` を外す
  - [ ] 6.3 ログインとログアウトの E2E を 1 本足す。`bootTestRun` を用意する
- [ ] 7. 検査、CI、結果の記録

## 完了の判定

- [ ] デモ項目の「ログインしないと使えない」が通る
- [ ] 管理者がログインとログアウトをでき、停止した利用者は入れない
- [ ] ログインの成功と失敗が、監査ログに残る
- [ ] トークンのない更新と、一覧にない URL が拒否される
- [ ] パスワードが、ログにも監査ログにも出ない
- [ ] `check`、`e2eTest`、CI が成功する

## 判断してほしい点

| # | 内容 | 提案 | 理由 |
| :--- | :--- | :--- | :--- |
| 1 | ログイン ID に使える文字 | 英小文字、数字、`.`、`_`、`-` だけ | `Sato` と `sato` が別人になる取り違えを防ぐ |
| 2 | 最初の利用者 | 管理者 `admin` の 1 名だけ。所属は、仮に生産管理課 | ほかの利用者は、2-2 の画面で登録できる。所属は必須の項目で、管理者がどの部門の人かは決まっていない |
| 3 | 部門のコード | 100 生産管理課、110 資材課、200 プレス加工課、210 製品仕上課、220 板金加工課、300 設計課、310 金型製作課、400 品質管理課、500 営業、900 社長 | 設計で決まっているのは「3 桁の数字」と 100 だけ。社内で使っているコードがあれば、それに合わせる |
| 4 | 監査ログの書き込みの接続 | ログインの記録は、アプリケーションと同じ接続プールを使う | 設計の「別の接続プール」は業務の操作のための決まり。業務の監査を始める 1-3-2 で用意する |

## AI の仮定

| 仮定 | 違う場合の影響 |
| :--- | :--- |
| 初回のパスワード設定を済ませたかを表す列は、設計にない。2-1 で足す | 2-1 のスキーマの変更が、この Bolt に移る |
| 担当者と利用者は 1 対 1 とは限らない（一意の制約を付けない） | 制約を 1 つ足す |

## リスク

| リスク | 対策 |
| :--- | :--- |
| ロックがない間に、総当たりを受ける | 2-1 が終わるまで配備しない |
| ログイン ID の欄に、誤ってパスワードを入れると、監査ログに残る | 監査ログを見られる人を、2-3 で管理者に限る |
| 認証を入れると、稼働の確認とブラウザのテストが止まる | 公開する URL の一覧をテストで固定する |
