-- 検査の不良内容（US-53）。
CREATE TABLE "不良データ" (
    "ID" SERIAL PRIMARY KEY,
    "工程検査番号" VARCHAR(20) NOT NULL,
    "工程コード" VARCHAR(20) NOT NULL,
    "原因区分" VARCHAR(10) NOT NULL,
    "内容" VARCHAR(200) NOT NULL,
    "数量" INTEGER NOT NULL,
    "確定要求ID" UUID NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_不良_確定要求ID" UNIQUE ("確定要求ID"),
    CONSTRAINT "FK_不良_工程検査" FOREIGN KEY ("工程検査番号") REFERENCES "工程検査データ" ("工程検査番号"),
    CONSTRAINT "FK_不良_工程" FOREIGN KEY ("工程コード") REFERENCES "工程マスタ" ("工程コード"),
    CONSTRAINT "CK_不良_原因区分" CHECK ("原因区分" IN ('材料', '段取と金型', '加工', '組付', '仕上', 'その他')),
    CONSTRAINT "CK_不良_数量" CHECK ("数量" > 0)
);
CREATE INDEX "IDX_不良_工程検査番号" ON "不良データ" ("工程検査番号");
COMMENT ON TABLE "不良データ" IS '検査の不良内容の記録 [append-only]';
COMMENT ON COLUMN "不良データ"."ID" IS '連番';
COMMENT ON COLUMN "不良データ"."工程検査番号" IS '不合格があった検査';
COMMENT ON COLUMN "不良データ"."工程コード" IS '原因の工程';
COMMENT ON COLUMN "不良データ"."原因区分" IS '原因の区分';
COMMENT ON COLUMN "不良データ"."内容" IS '不良の内容';
COMMENT ON COLUMN "不良データ"."数量" IS '不良の数';
COMMENT ON COLUMN "不良データ"."確定要求ID" IS '同じ登録の送り直しを見分ける番号';
COMMENT ON COLUMN "不良データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "不良データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "不良データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "不良データ"."更新者" IS '最終更新した利用者のログイン ID';
