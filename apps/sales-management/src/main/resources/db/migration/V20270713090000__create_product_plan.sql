-- 商品企画（US-27。IT26 Bolt 101-2）。企画・試作・判断は追記だけ。状態は、試作と判断の有無から導く（列には持たない）。
CREATE TABLE "商品企画データ" (
    "ID" SERIAL PRIMARY KEY,
    "企画番号" VARCHAR(30) NOT NULL UNIQUE,
    "名称" VARCHAR(100) NOT NULL,
    "狙い" VARCHAR(500) NOT NULL,
    "想定販路" VARCHAR(200) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "商品企画データ" IS '商品企画。企画を起こした記録。状態は、企画試作データと企画判断データから導く [append-only]';
COMMENT ON COLUMN "商品企画データ"."ID" IS '連番';
COMMENT ON COLUMN "商品企画データ"."企画番号" IS '企画番号';
COMMENT ON COLUMN "商品企画データ"."名称" IS '企画の名称';
COMMENT ON COLUMN "商品企画データ"."狙い" IS '企画の狙い';
COMMENT ON COLUMN "商品企画データ"."想定販路" IS '想定する販路（空でもよい）';
COMMENT ON COLUMN "商品企画データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "商品企画データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "商品企画データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "商品企画データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "企画試作データ" (
    "ID" SERIAL PRIMARY KEY,
    "企画ID" INTEGER NOT NULL REFERENCES "商品企画データ" ("ID"),
    "メモ" VARCHAR(500) NOT NULL,
    "原価見込み" INTEGER NOT NULL CHECK ("原価見込み" >= 0),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
CREATE INDEX "企画試作データ_企画ID" ON "企画試作データ" ("企画ID");
COMMENT ON TABLE "企画試作データ" IS '試作の記録。職人が残す、結果のメモと原価の見込み [append-only]';
COMMENT ON COLUMN "企画試作データ"."ID" IS '連番';
COMMENT ON COLUMN "企画試作データ"."企画ID" IS '試作した企画';
COMMENT ON COLUMN "企画試作データ"."メモ" IS '試作の結果のメモ（個人情報を入れない）';
COMMENT ON COLUMN "企画試作データ"."原価見込み" IS '1 個あたりの原価の見込み（円）';
COMMENT ON COLUMN "企画試作データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "企画試作データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "企画試作データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "企画試作データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "企画判断データ" (
    "ID" SERIAL PRIMARY KEY,
    "企画ID" INTEGER NOT NULL REFERENCES "商品企画データ" ("ID"),
    "状態" VARCHAR(10) NOT NULL CHECK ("状態" IN ('採用', '見送り', '商品登録済', '販売中')),
    "理由" VARCHAR(500),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("企画ID", "状態"),
    CONSTRAINT "企画判断データ_採否には理由" CHECK ("状態" NOT IN ('採用', '見送り') OR "理由" IS NOT NULL)
);
COMMENT ON TABLE "企画判断データ" IS '採否と、そのあとの状態（商品登録済・販売中）。同じ状態は 1 回だけ [append-only]';
COMMENT ON COLUMN "企画判断データ"."ID" IS '連番';
COMMENT ON COLUMN "企画判断データ"."企画ID" IS '判断した企画';
COMMENT ON COLUMN "企画判断データ"."状態" IS '採用、見送り、商品登録済、販売中';
COMMENT ON COLUMN "企画判断データ"."理由" IS '採用・見送りの理由（個人情報を入れない）。商品登録済・販売中は空';
COMMENT ON COLUMN "企画判断データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "企画判断データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "企画判断データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "企画判断データ"."更新者" IS '最終更新した利用者のログイン ID';

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('PRODUCTPLAN', '企画番号', 'PLAN', 'DAILY', 4, 'system', 'system');
