-- 商品と販路別の単価（データモデル 4.3）。

CREATE TABLE "商品マスタ" (
    "商品コード" VARCHAR(20) PRIMARY KEY,
    "商品正式名" VARCHAR(100) NOT NULL,
    "商品名" VARCHAR(100) NOT NULL,
    "商品名カナ" VARCHAR(100) NOT NULL,
    "会計区分" "会計区分" NOT NULL,
    "販売単位" "販売単位" NOT NULL,
    "温度帯" "温度帯" NOT NULL,
    "円未満丸め" "円未満丸め" DEFAULT '切り捨て' NOT NULL,
    "規格" VARCHAR(100),
    "標準原価" DECIMAL(15,2),
    "税区分" "税区分" NOT NULL,
    "税率区分" "税率区分" NOT NULL,
    "商品分類コード" VARCHAR(8) NOT NULL REFERENCES "商品分類マスタ" ("商品分類コード"),
    "在庫管理対象区分" BOOLEAN NOT NULL,
    "在庫引当区分" BOOLEAN NOT NULL,
    "仕入先コード" VARCHAR(10) REFERENCES "取引先マスタ" ("取引先コード"),
    "販売終了日" DATE,
    "バージョン" INTEGER DEFAULT 0 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "商品マスタ" IS '商品。物理削除せず、販売終了日で終了を表す';
COMMENT ON COLUMN "商品マスタ"."商品コード" IS '商品コード';
COMMENT ON COLUMN "商品マスタ"."商品正式名" IS '正式名称';
COMMENT ON COLUMN "商品マスタ"."商品名" IS '商品名';
COMMENT ON COLUMN "商品マスタ"."商品名カナ" IS '商品名の読み';
COMMENT ON COLUMN "商品マスタ"."会計区分" IS '会計上の区分';
COMMENT ON COLUMN "商品マスタ"."販売単位" IS '販売単位';
COMMENT ON COLUMN "商品マスタ"."温度帯" IS '温度帯';
COMMENT ON COLUMN "商品マスタ"."円未満丸め" IS '円未満の丸め方';
COMMENT ON COLUMN "商品マスタ"."規格" IS '内容量と入数';
COMMENT ON COLUMN "商品マスタ"."標準原価" IS '標準原価';
COMMENT ON COLUMN "商品マスタ"."税区分" IS '税区分';
COMMENT ON COLUMN "商品マスタ"."税率区分" IS '税率区分';
COMMENT ON COLUMN "商品マスタ"."商品分類コード" IS '商品分類';
COMMENT ON COLUMN "商品マスタ"."在庫管理対象区分" IS '在庫を管理するか';
COMMENT ON COLUMN "商品マスタ"."在庫引当区分" IS '在庫を引き当てるか';
COMMENT ON COLUMN "商品マスタ"."仕入先コード" IS '仕入先';
COMMENT ON COLUMN "商品マスタ"."販売終了日" IS '販売を終える日';
COMMENT ON COLUMN "商品マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "商品マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "商品マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "商品マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "商品マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "販路別販売単価" (
    "商品コード" VARCHAR(20) NOT NULL REFERENCES "商品マスタ" ("商品コード"),
    "販路" "販路" NOT NULL,
    "適用開始日" DATE NOT NULL,
    "適用終了日" DATE,
    "販売単価" DECIMAL(15,2) NOT NULL CHECK ("販売単価" >= 1),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("商品コード", "販路", "適用開始日"),
    CHECK ("適用終了日" IS NULL OR "適用開始日" <= "適用終了日")
);
COMMENT ON TABLE "販路別販売単価" IS '販路と適用期間ごとの単価';
COMMENT ON COLUMN "販路別販売単価"."商品コード" IS '商品';
COMMENT ON COLUMN "販路別販売単価"."販路" IS '販路';
COMMENT ON COLUMN "販路別販売単価"."適用開始日" IS '適用開始日';
COMMENT ON COLUMN "販路別販売単価"."適用終了日" IS '適用終了日';
COMMENT ON COLUMN "販路別販売単価"."販売単価" IS '計量売りは円/100g、個数売りは円/個';
COMMENT ON COLUMN "販路別販売単価"."作成日時" IS '作成日時';
COMMENT ON COLUMN "販路別販売単価"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "販路別販売単価"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "販路別販売単価"."更新者" IS '最終更新した利用者のログイン ID';
