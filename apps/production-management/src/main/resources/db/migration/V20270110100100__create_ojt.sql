-- OJT の計画と実績（US-52）。
CREATE TABLE "OJT計画データ" (
    "OJT番号" SERIAL PRIMARY KEY,
    "担当者コード" VARCHAR(20) NOT NULL,
    "指導者コード" VARCHAR(20) NOT NULL,
    "技能ID" INTEGER NOT NULL,
    "目標レベル" VARCHAR(10) NOT NULL,
    "開始日" DATE NOT NULL,
    "終了日" DATE NOT NULL,
    "取消" BOOLEAN DEFAULT FALSE NOT NULL,
    "確定要求ID" UUID NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_OJT計画_確定要求ID" UNIQUE ("確定要求ID"),
    CONSTRAINT "FK_OJT計画_担当者" FOREIGN KEY ("担当者コード") REFERENCES "担当者マスタ" ("担当者コード"),
    CONSTRAINT "FK_OJT計画_指導者" FOREIGN KEY ("指導者コード") REFERENCES "担当者マスタ" ("担当者コード"),
    CONSTRAINT "FK_OJT計画_技能" FOREIGN KEY ("技能ID") REFERENCES "技能マスタ" ("技能ID"),
    CONSTRAINT "CK_OJT計画_目標" CHECK ("目標レベル" IN ('未経験', '指導付き', '単独', '指導可')),
    CONSTRAINT "CK_OJT計画_期間" CHECK ("終了日" >= "開始日")
);
CREATE TRIGGER "TR_OJT計画_変更履歴" AFTER UPDATE ON "OJT計画データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('OJT番号');
COMMENT ON TABLE "OJT計画データ" IS 'OJT の計画 [no-delete]';
COMMENT ON COLUMN "OJT計画データ"."OJT番号" IS '連番';
COMMENT ON COLUMN "OJT計画データ"."担当者コード" IS '習う人';
COMMENT ON COLUMN "OJT計画データ"."指導者コード" IS '教える人';
COMMENT ON COLUMN "OJT計画データ"."技能ID" IS '技能';
COMMENT ON COLUMN "OJT計画データ"."目標レベル" IS '目指すレベル';
COMMENT ON COLUMN "OJT計画データ"."開始日" IS '開始日';
COMMENT ON COLUMN "OJT計画データ"."終了日" IS '終了日';
COMMENT ON COLUMN "OJT計画データ"."取消" IS '取り消した計画';
COMMENT ON COLUMN "OJT計画データ"."確定要求ID" IS '同じ登録の送り直しを見分ける番号';
COMMENT ON COLUMN "OJT計画データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "OJT計画データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "OJT計画データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "OJT計画データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "OJT実績データ" (
    "ID" SERIAL PRIMARY KEY,
    "OJT番号" INTEGER NOT NULL,
    "実施日" DATE NOT NULL,
    "内容" VARCHAR(500) NOT NULL,
    "案件番号" VARCHAR(20),
    "工程" VARCHAR(10),
    "取消" BOOLEAN DEFAULT FALSE NOT NULL,
    "確定要求ID" UUID NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_OJT実績_確定要求ID" UNIQUE ("確定要求ID"),
    CONSTRAINT "FK_OJT実績_計画" FOREIGN KEY ("OJT番号") REFERENCES "OJT計画データ" ("OJT番号"),
    CONSTRAINT "FK_OJT実績_案件工程" FOREIGN KEY ("案件番号", "工程") REFERENCES "案件工程データ" ("案件番号", "工程")
);
CREATE INDEX "IDX_OJT実績_OJT番号" ON "OJT実績データ" ("OJT番号");
CREATE TRIGGER "TR_OJT実績_変更履歴" AFTER UPDATE ON "OJT実績データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('ID');
COMMENT ON TABLE "OJT実績データ" IS 'OJT の実績 [no-delete]';
COMMENT ON COLUMN "OJT実績データ"."ID" IS '連番';
COMMENT ON COLUMN "OJT実績データ"."OJT番号" IS '計画';
COMMENT ON COLUMN "OJT実績データ"."実施日" IS '実施した日';
COMMENT ON COLUMN "OJT実績データ"."内容" IS 'したこと';
COMMENT ON COLUMN "OJT実績データ"."案件番号" IS '結び付けた金型製作の案件';
COMMENT ON COLUMN "OJT実績データ"."工程" IS '結び付けた案件の工程';
COMMENT ON COLUMN "OJT実績データ"."取消" IS '取り消した実績';
COMMENT ON COLUMN "OJT実績データ"."確定要求ID" IS '同じ登録の送り直しを見分ける番号';
COMMENT ON COLUMN "OJT実績データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "OJT実績データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "OJT実績データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "OJT実績データ"."更新者" IS '最終更新した利用者のログイン ID';
