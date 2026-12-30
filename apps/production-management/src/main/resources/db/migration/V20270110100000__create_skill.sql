-- 技能マップと作業標準（US-51）。
CREATE TABLE "技能マスタ" (
    "技能ID" SERIAL PRIMARY KEY,
    "技能名" VARCHAR(50) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_技能_技能名" UNIQUE ("技能名")
);
COMMENT ON TABLE "技能マスタ" IS '承継したい技能 [append-only]';
COMMENT ON COLUMN "技能マスタ"."技能ID" IS '連番';
COMMENT ON COLUMN "技能マスタ"."技能名" IS '技能の名前';
COMMENT ON COLUMN "技能マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "技能マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "技能マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "技能マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "技能マップデータ" (
    "技能ID" INTEGER NOT NULL,
    "担当者コード" VARCHAR(20) NOT NULL,
    "レベル" VARCHAR(10) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "PK_技能マップ" PRIMARY KEY ("技能ID", "担当者コード"),
    CONSTRAINT "FK_技能マップ_技能" FOREIGN KEY ("技能ID") REFERENCES "技能マスタ" ("技能ID"),
    CONSTRAINT "FK_技能マップ_担当者" FOREIGN KEY ("担当者コード") REFERENCES "担当者マスタ" ("担当者コード"),
    CONSTRAINT "CK_技能マップ_レベル" CHECK ("レベル" IN ('未経験', '指導付き', '単独', '指導可'))
);
CREATE TRIGGER "TR_技能マップ_変更履歴" AFTER UPDATE ON "技能マップデータ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('技能ID', '担当者コード');
COMMENT ON TABLE "技能マップデータ" IS '担当者ごとの技能のレベル [no-delete]';
COMMENT ON COLUMN "技能マップデータ"."技能ID" IS '技能';
COMMENT ON COLUMN "技能マップデータ"."担当者コード" IS '担当者';
COMMENT ON COLUMN "技能マップデータ"."レベル" IS 'どこまでできるか';
COMMENT ON COLUMN "技能マップデータ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "技能マップデータ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "技能マップデータ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "技能マップデータ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "作業標準データ" (
    "ID" SERIAL PRIMARY KEY,
    "技能ID" INTEGER NOT NULL,
    "版" INTEGER NOT NULL,
    "本文" VARCHAR(2000) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_作業標準_技能_版" UNIQUE ("技能ID", "版"),
    CONSTRAINT "FK_作業標準_技能" FOREIGN KEY ("技能ID") REFERENCES "技能マスタ" ("技能ID"),
    CONSTRAINT "CK_作業標準_版" CHECK ("版" >= 1)
);
COMMENT ON TABLE "作業標準データ" IS '技能の手順と判断基準。版ごとに残す [append-only]';
COMMENT ON COLUMN "作業標準データ"."ID" IS '連番';
COMMENT ON COLUMN "作業標準データ"."技能ID" IS '技能';
COMMENT ON COLUMN "作業標準データ"."版" IS '直すたびに増える番号';
COMMENT ON COLUMN "作業標準データ"."本文" IS '手順と判断基準';
COMMENT ON COLUMN "作業標準データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "作業標準データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "作業標準データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "作業標準データ"."更新者" IS '最終更新した利用者のログイン ID';
