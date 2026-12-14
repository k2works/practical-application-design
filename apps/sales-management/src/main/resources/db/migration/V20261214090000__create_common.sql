-- 共通の表。表の説明の末尾の印で、afterMigrate がアプリケーションの権限を絞る（データモデル 7.5）。

CREATE TABLE "変更履歴データ" (
    "ID"           SERIAL PRIMARY KEY,
    "テーブル名"   VARCHAR(100) NOT NULL,
    "レコードID"   VARCHAR(100) NOT NULL,
    "操作種別"     VARCHAR(10) NOT NULL CHECK ("操作種別" IN ('INSERT', 'UPDATE', 'DELETE')),
    "変更日時"     TIMESTAMP NOT NULL,
    "変更者"       VARCHAR(50) NOT NULL,
    "変更前データ" JSONB,
    "変更後データ" JSONB,
    "変更理由"     TEXT,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者"   VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者"   VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "変更履歴データ" IS 'マスタの変更前後の値の記録 [append-only]';
COMMENT ON COLUMN "変更履歴データ"."ID" IS '連番';
COMMENT ON COLUMN "変更履歴データ"."テーブル名" IS '変更した表';
COMMENT ON COLUMN "変更履歴データ"."レコードID" IS '変更した行';
COMMENT ON COLUMN "変更履歴データ"."操作種別" IS 'INSERT、UPDATE、DELETE';
COMMENT ON COLUMN "変更履歴データ"."変更日時" IS '変更した日時';
COMMENT ON COLUMN "変更履歴データ"."変更者" IS '変更した利用者のログイン ID';
COMMENT ON COLUMN "変更履歴データ"."変更前データ" IS '変更前の値';
COMMENT ON COLUMN "変更履歴データ"."変更後データ" IS '変更後の値';
COMMENT ON COLUMN "変更履歴データ"."変更理由" IS '任意の理由';
COMMENT ON COLUMN "変更履歴データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "変更履歴データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "変更履歴データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "変更履歴データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "採番マスタ" (
    "採番コード"   VARCHAR(20) PRIMARY KEY,
    "採番名"       VARCHAR(100) NOT NULL,
    "プレフィックス" VARCHAR(10) NOT NULL,
    "採番形式"     VARCHAR(20) NOT NULL CHECK ("採番形式" IN ('YEARLY', 'MONTHLY', 'DAILY', 'SEQUENTIAL')),
    "桁数"         INTEGER NOT NULL CHECK ("桁数" > 0),
    "現在値"       BIGINT DEFAULT 0 NOT NULL,
    "最終採番日"   DATE,
    "リセット対象" BOOLEAN DEFAULT FALSE NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者"   VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者"   VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "採番マスタ" IS '伝票番号などの採番の定義';
COMMENT ON COLUMN "採番マスタ"."採番コード" IS '採番の種類';
COMMENT ON COLUMN "採番マスタ"."採番名" IS '名称';
COMMENT ON COLUMN "採番マスタ"."プレフィックス" IS '番号の先頭の文字';
COMMENT ON COLUMN "採番マスタ"."採番形式" IS '連番を区切る単位';
COMMENT ON COLUMN "採番マスタ"."桁数" IS '連番の桁数';
COMMENT ON COLUMN "採番マスタ"."現在値" IS '区切らない採番の現在値';
COMMENT ON COLUMN "採番マスタ"."最終採番日" IS '最後に採番した日';
COMMENT ON COLUMN "採番マスタ"."リセット対象" IS '連番を区切りで戻すか';
COMMENT ON COLUMN "採番マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "採番マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "採番マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "採番マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "採番履歴データ" (
    "ID"         SERIAL PRIMARY KEY,
    "採番コード" VARCHAR(20) NOT NULL REFERENCES "採番マスタ" ("採番コード"),
    "採番年月"   VARCHAR(8) NOT NULL,
    "最終番号"   BIGINT NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者"   VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者"   VARCHAR(50) NOT NULL,
    UNIQUE ("採番コード", "採番年月")
);
COMMENT ON TABLE "採番履歴データ" IS '期間ごとの採番の最終番号 [no-delete]';
COMMENT ON COLUMN "採番履歴データ"."ID" IS '連番';
COMMENT ON COLUMN "採番履歴データ"."採番コード" IS '採番の種類';
COMMENT ON COLUMN "採番履歴データ"."採番年月" IS '連番を区切る年、年月、年月日';
COMMENT ON COLUMN "採番履歴データ"."最終番号" IS '発番した最後の番号';
COMMENT ON COLUMN "採番履歴データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "採番履歴データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "採番履歴データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "採番履歴データ"."更新者" IS '最終更新した利用者のログイン ID';
