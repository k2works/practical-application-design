-- 単位と品目。Phase 1 の品目は製品だけ。

CREATE TYPE "品目区分" AS ENUM ('製品', '半製品', '中間品', '部品', '材料', '原料', '資材');
CREATE TYPE "製品区分" AS ENUM ('プレス加工製品', '板金加工製品');

CREATE TABLE "単位マスタ" (
    "単位コード" VARCHAR(10) PRIMARY KEY,
    "単位記号" VARCHAR(10) NOT NULL,
    "単位名" VARCHAR(50) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "単位マスタ" IS '数量の単位 [no-delete]';
COMMENT ON COLUMN "単位マスタ"."単位コード" IS '単位の識別子';
COMMENT ON COLUMN "単位マスタ"."単位記号" IS '画面と帳票に出す表記';
COMMENT ON COLUMN "単位マスタ"."単位名" IS '名称';
COMMENT ON COLUMN "単位マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "単位マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "単位マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "単位マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "品目マスタ" (
    "ID" SERIAL PRIMARY KEY,
    "品目コード" VARCHAR(20) NOT NULL,
    "品名" VARCHAR(100) NOT NULL,
    "品名カナ" VARCHAR(100),
    "品目区分" "品目区分" NOT NULL,
    "製品区分" "製品区分",
    "材質" VARCHAR(50),
    "価格帯" VARCHAR(50),
    "単位コード" VARCHAR(10) NOT NULL,
    "適用停止日" DATE,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_品目_品目コード" UNIQUE ("品目コード"),
    CONSTRAINT "FK_品目_単位" FOREIGN KEY ("単位コード") REFERENCES "単位マスタ" ("単位コード"),
    CONSTRAINT "CK_品目_品名" CHECK (btrim("品名") <> ''),
    CONSTRAINT "CK_品目_製品区分" CHECK (("品目区分" = '製品') = ("製品区分" IS NOT NULL)),
    CONSTRAINT "CK_品目_製品の材質" CHECK ("品目区分" <> '製品' OR "材質" IS NOT NULL)
);
CREATE INDEX "IDX_品目_品目区分" ON "品目マスタ" ("品目区分");
COMMENT ON TABLE "品目マスタ" IS '品目。Phase 1 は製品だけ [no-delete]';
COMMENT ON COLUMN "品目マスタ"."ID" IS '連番';
COMMENT ON COLUMN "品目マスタ"."品目コード" IS '製品は PROD- と 4 桁の連番';
COMMENT ON COLUMN "品目マスタ"."品名" IS '製品名';
COMMENT ON COLUMN "品目マスタ"."品名カナ" IS '製品名の読み';
COMMENT ON COLUMN "品目マスタ"."品目区分" IS 'Phase 1 は製品だけを使う';
COMMENT ON COLUMN "品目マスタ"."製品区分" IS '製品だけが持つ';
COMMENT ON COLUMN "品目マスタ"."材質" IS '製品では必須';
COMMENT ON COLUMN "品目マスタ"."価格帯" IS '任意の文字列';
COMMENT ON COLUMN "品目マスタ"."単位コード" IS '数量の単位';
COMMENT ON COLUMN "品目マスタ"."適用停止日" IS '新しく使えなくなる日';
COMMENT ON COLUMN "品目マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "品目マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "品目マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "品目マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "品目マスタ"."更新者" IS '最終更新した利用者のログイン ID';
