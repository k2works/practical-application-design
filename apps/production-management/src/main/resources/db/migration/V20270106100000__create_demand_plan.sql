-- 販売予測と需要計画（US-40、41）。
CREATE TABLE "販売予測データ" (
    "ID" SERIAL PRIMARY KEY,
    "取引先コード" VARCHAR(20) NOT NULL,
    "ファイル名" VARCHAR(200) NOT NULL,
    "確定要求ID" UUID NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_販売予測_確定要求ID" UNIQUE ("確定要求ID"),
    CONSTRAINT "FK_販売予測_取引先" FOREIGN KEY ("取引先コード") REFERENCES "取引先マスタ" ("取引先コード")
);
COMMENT ON TABLE "販売予測データ" IS '取り込んだ販売予測の版 [append-only]';
COMMENT ON COLUMN "販売予測データ"."ID" IS '連番。大きいほど新しい版';
COMMENT ON COLUMN "販売予測データ"."取引先コード" IS '予測を出した顧客';
COMMENT ON COLUMN "販売予測データ"."ファイル名" IS '取り込んだファイルの名前';
COMMENT ON COLUMN "販売予測データ"."確定要求ID" IS '同じ画面からの 2 度の登録を防ぐ番号';
COMMENT ON COLUMN "販売予測データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "販売予測データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "販売予測データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "販売予測データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "販売予測明細データ" (
    "ID" SERIAL PRIMARY KEY,
    "販売予測ID" INTEGER NOT NULL,
    "品目コード" VARCHAR(20) NOT NULL,
    "対象月" DATE NOT NULL,
    "数量" INTEGER NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_販売予測明細_版_品目_月" UNIQUE ("販売予測ID", "品目コード", "対象月"),
    CONSTRAINT "FK_販売予測明細_版" FOREIGN KEY ("販売予測ID") REFERENCES "販売予測データ" ("ID"),
    CONSTRAINT "FK_販売予測明細_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "CK_販売予測明細_数量" CHECK ("数量" >= 0)
);
COMMENT ON TABLE "販売予測明細データ" IS '販売予測の、製品と月ごとの数 [append-only]';
COMMENT ON COLUMN "販売予測明細データ"."ID" IS '連番';
COMMENT ON COLUMN "販売予測明細データ"."販売予測ID" IS '取り込んだ版';
COMMENT ON COLUMN "販売予測明細データ"."品目コード" IS '製品';
COMMENT ON COLUMN "販売予測明細データ"."対象月" IS '月の 1 日';
COMMENT ON COLUMN "販売予測明細データ"."数量" IS '予測の数';
COMMENT ON COLUMN "販売予測明細データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "販売予測明細データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "販売予測明細データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "販売予測明細データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "需要計画データ" (
    "ID" SERIAL PRIMARY KEY,
    "品目コード" VARCHAR(20) NOT NULL,
    "対象月" DATE NOT NULL,
    "数量" INTEGER NOT NULL,
    "根拠予測数" INTEGER NOT NULL,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_需要計画_品目_月" UNIQUE ("品目コード", "対象月"),
    CONSTRAINT "FK_需要計画_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "CK_需要計画_数量" CHECK ("数量" >= 0)
);
COMMENT ON TABLE "需要計画データ" IS '確定した需要計画 [no-delete]';
COMMENT ON COLUMN "需要計画データ"."ID" IS '連番';
COMMENT ON COLUMN "需要計画データ"."品目コード" IS '製品';
COMMENT ON COLUMN "需要計画データ"."対象月" IS '月の 1 日';
COMMENT ON COLUMN "需要計画データ"."数量" IS '確定した需要の数';
COMMENT ON COLUMN "需要計画データ"."根拠予測数" IS '確定したときの販売予測の合計';
COMMENT ON COLUMN "需要計画データ"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "需要計画データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "需要計画データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "需要計画データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "需要計画データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TRIGGER "TR_需要計画_変更履歴" AFTER UPDATE ON "需要計画データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('品目コード', '対象月');
