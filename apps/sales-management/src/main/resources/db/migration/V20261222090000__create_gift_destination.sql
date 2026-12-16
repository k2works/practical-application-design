-- ギフト送付先（US-10。データモデル 5 章の出荷先マスタ）。無効にするだけで消さない。
-- 郵便番号・住所 2 は、EC・卸売の IT で足す。

CREATE TABLE "出荷先マスタ" (
    "取引先コード" VARCHAR(10) NOT NULL,
    "顧客枝番" VARCHAR(2) NOT NULL,
    "出荷先番号" INTEGER NOT NULL,
    "出荷先名" VARCHAR(100) NOT NULL,
    "出荷先住所1" VARCHAR(200) NOT NULL,
    "出荷先電話番号" VARCHAR(20) NOT NULL,
    "有効" BOOLEAN DEFAULT TRUE NOT NULL,
    "バージョン" INTEGER DEFAULT 0 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("取引先コード", "顧客枝番", "出荷先番号"),
    FOREIGN KEY ("取引先コード", "顧客枝番") REFERENCES "顧客マスタ" ("取引先コード", "顧客枝番")
);
COMMENT ON TABLE "出荷先マスタ" IS 'ギフト送付先。無効にするだけで消さない [no-delete]';
COMMENT ON COLUMN "出荷先マスタ"."取引先コード" IS '顧客の取引先コード';
COMMENT ON COLUMN "出荷先マスタ"."顧客枝番" IS '顧客の枝番';
COMMENT ON COLUMN "出荷先マスタ"."出荷先番号" IS '顧客ごとに 1 から数える番号';
COMMENT ON COLUMN "出荷先マスタ"."出荷先名" IS '宛名';
COMMENT ON COLUMN "出荷先マスタ"."出荷先住所1" IS '住所';
COMMENT ON COLUMN "出荷先マスタ"."出荷先電話番号" IS '電話番号';
COMMENT ON COLUMN "出荷先マスタ"."有効" IS '使わなくなったら FALSE にする';
COMMENT ON COLUMN "出荷先マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "出荷先マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "出荷先マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "出荷先マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "出荷先マスタ"."更新者" IS '最終更新した利用者のログイン ID';
