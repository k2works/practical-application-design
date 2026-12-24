-- 補充入庫（完成入庫。US-31。IT24 Bolt 94-1）。在庫区分に「製品」を足し、完成入庫データを追記だけで持つ。
ALTER TABLE "在庫ロット" ADD CONSTRAINT "在庫ロット_在庫区分の値" CHECK ("在庫区分" IN ('原料', '製品'));
COMMENT ON COLUMN "在庫ロット"."在庫区分" IS '原料（入荷）、製品（完成入庫）。仕掛品は Phase 3 で足す';

CREATE TABLE "完成入庫データ" (
    "ID" SERIAL PRIMARY KEY,
    "完成入庫番号" VARCHAR(20) NOT NULL UNIQUE,
    "商品コード" VARCHAR(20) NOT NULL REFERENCES "商品マスタ" ("商品コード"),
    "完成日" DATE NOT NULL,
    "数量" INTEGER NOT NULL CHECK ("数量" >= 1),
    "期限" DATE NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "完成入庫データ" IS '製造指示なしの補充入庫（完成品の入庫）の記録 [append-only]';
COMMENT ON COLUMN "完成入庫データ"."ID" IS '連番';
COMMENT ON COLUMN "完成入庫データ"."完成入庫番号" IS '完成入庫番号';
COMMENT ON COLUMN "完成入庫データ"."商品コード" IS '作った完成品';
COMMENT ON COLUMN "完成入庫データ"."完成日" IS '完成した日（記録した日）';
COMMENT ON COLUMN "完成入庫データ"."数量" IS '作った数量（個数売りは個、計量売りは g）';
COMMENT ON COLUMN "完成入庫データ"."期限" IS '完成品の期限';
COMMENT ON COLUMN "完成入庫データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "完成入庫データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "完成入庫データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "完成入庫データ"."更新者" IS '最終更新した利用者のログイン ID';

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('PRODUCTION', '完成入庫番号', 'PR', 'DAILY', 4, 'system', 'system');
