-- 試作の写真（US-27、E3。IT26 Bolt 101-4）。追記だけ。1 つの試作に 1 枚まで、JPEG か PNG、1 MB まで。DB に持つ。
-- 試作は、企画の中の連番（記録の古い順に 1 から）で指す。
CREATE TABLE "企画写真データ" (
    "ID" SERIAL PRIMARY KEY,
    "企画ID" INTEGER NOT NULL REFERENCES "商品企画データ" ("ID"),
    "試作の連番" INTEGER NOT NULL CHECK ("試作の連番" >= 1),
    "種類" VARCHAR(10) NOT NULL CHECK ("種類" IN ('JPEG', 'PNG')),
    "内容" BYTEA NOT NULL,
    "大きさ" INTEGER NOT NULL CHECK ("大きさ" BETWEEN 1 AND 1048576),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("企画ID", "試作の連番")
);
COMMENT ON TABLE "企画写真データ" IS '試作の写真。1 つの試作に 1 枚まで、JPEG か PNG、1 MB まで [append-only]';
COMMENT ON COLUMN "企画写真データ"."ID" IS '連番';
COMMENT ON COLUMN "企画写真データ"."企画ID" IS '写真の企画';
COMMENT ON COLUMN "企画写真データ"."試作の連番" IS '企画の中の試作の連番（記録の古い順に 1 から）';
COMMENT ON COLUMN "企画写真データ"."種類" IS '写真の種類（中身の先頭で判定した値）';
COMMENT ON COLUMN "企画写真データ"."内容" IS '写真の中身';
COMMENT ON COLUMN "企画写真データ"."大きさ" IS '写真の大きさ（バイト）';
COMMENT ON COLUMN "企画写真データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "企画写真データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "企画写真データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "企画写真データ"."更新者" IS '最終更新した利用者のログイン ID';
