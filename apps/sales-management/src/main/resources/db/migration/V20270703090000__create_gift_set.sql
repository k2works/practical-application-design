-- ギフトセットの構成（US-05。IT20 Bolt 81-1）。構成を変えるときは、版を足す。既存の版は変えない。

CREATE TABLE "ギフトセット構成データ" (
    "ID" SERIAL PRIMARY KEY,
    "ギフト商品コード" VARCHAR(20) NOT NULL REFERENCES "商品マスタ" ("商品コード"),
    "構成版" INTEGER NOT NULL CHECK ("構成版" >= 1),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("ギフト商品コード", "構成版")
);
COMMENT ON TABLE "ギフトセット構成データ" IS 'ギフトセットの構成の版 [append-only]';
COMMENT ON COLUMN "ギフトセット構成データ"."ID" IS '連番';
COMMENT ON COLUMN "ギフトセット構成データ"."ギフト商品コード" IS 'ギフトセットの商品';
COMMENT ON COLUMN "ギフトセット構成データ"."構成版" IS '構成の版。1 から増やす';
COMMENT ON COLUMN "ギフトセット構成データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "ギフトセット構成データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "ギフトセット構成データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "ギフトセット構成データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "ギフトセット構成明細" (
    "ID" SERIAL PRIMARY KEY,
    "構成ID" INTEGER NOT NULL REFERENCES "ギフトセット構成データ" ("ID"),
    "構成商品コード" VARCHAR(20) NOT NULL REFERENCES "商品マスタ" ("商品コード"),
    "数量" INTEGER NOT NULL CHECK ("数量" >= 1),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("構成ID", "構成商品コード")
);
COMMENT ON TABLE "ギフトセット構成明細" IS 'ギフトセットに詰める商品と数量 [append-only]';
COMMENT ON COLUMN "ギフトセット構成明細"."ID" IS '連番';
COMMENT ON COLUMN "ギフトセット構成明細"."構成ID" IS '構成の版';
COMMENT ON COLUMN "ギフトセット構成明細"."構成商品コード" IS '詰める商品';
COMMENT ON COLUMN "ギフトセット構成明細"."数量" IS '詰める数';
COMMENT ON COLUMN "ギフトセット構成明細"."作成日時" IS '作成日時';
COMMENT ON COLUMN "ギフトセット構成明細"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "ギフトセット構成明細"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "ギフトセット構成明細"."更新者" IS '最終更新した利用者のログイン ID';
