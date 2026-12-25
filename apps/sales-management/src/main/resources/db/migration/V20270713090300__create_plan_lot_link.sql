-- 企画とロットの紐づけ（US-27、E4。IT26 Bolt 101-4）。追記だけ。外す操作は IT26 に入れない。同じロットを複数の企画に紐づけてよい。
-- ロットは、在庫の表を結ばず、商品コードとロット番号の値で指す（コンテキストの境界。残数と期限は在庫の入口から読む）。
CREATE TABLE "企画ロット紐づけデータ" (
    "ID" SERIAL PRIMARY KEY,
    "企画ID" INTEGER NOT NULL REFERENCES "商品企画データ" ("ID"),
    "商品コード" VARCHAR(20) NOT NULL,
    "ロット番号" VARCHAR(30) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("企画ID", "商品コード", "ロット番号")
);
COMMENT ON TABLE "企画ロット紐づけデータ" IS '商品企画に使う在庫ロットの紐づけ。ロットは商品コードとロット番号の値で指す [append-only]';
COMMENT ON COLUMN "企画ロット紐づけデータ"."ID" IS '連番';
COMMENT ON COLUMN "企画ロット紐づけデータ"."企画ID" IS '紐づけた企画';
COMMENT ON COLUMN "企画ロット紐づけデータ"."商品コード" IS '紐づけたロットの商品コード';
COMMENT ON COLUMN "企画ロット紐づけデータ"."ロット番号" IS '紐づけたロットのロット番号';
COMMENT ON COLUMN "企画ロット紐づけデータ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "企画ロット紐づけデータ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "企画ロット紐づけデータ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "企画ロット紐づけデータ"."更新者" IS '最終更新した利用者のログイン ID';
