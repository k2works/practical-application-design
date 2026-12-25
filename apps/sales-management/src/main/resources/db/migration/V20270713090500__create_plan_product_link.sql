-- 企画と商品の対応（US-28。IT26 Bolt 102-1）。追記だけ。1 つの企画から商品は 1 つ。
-- 商品は、product の表を結ばず、商品コードの値で指す（コンテキストの境界）。
CREATE TABLE "企画商品データ" (
    "ID" SERIAL PRIMARY KEY,
    "企画ID" INTEGER NOT NULL UNIQUE REFERENCES "商品企画データ" ("ID"),
    "商品コード" VARCHAR(20) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "企画商品データ" IS '商品企画から登録した商品の対応。1 つの企画から商品は 1 つ [append-only]';
COMMENT ON COLUMN "企画商品データ"."ID" IS '連番';
COMMENT ON COLUMN "企画商品データ"."企画ID" IS '登録の元の企画';
COMMENT ON COLUMN "企画商品データ"."商品コード" IS '企画から登録した商品の商品コード';
COMMENT ON COLUMN "企画商品データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "企画商品データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "企画商品データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "企画商品データ"."更新者" IS '最終更新した利用者のログイン ID';
