-- 月次の締めの操作を、追記だけで残す（データモデル 4.2、US-17・US-18）。

CREATE TABLE "会計期間履歴データ" (
    "ID" SERIAL PRIMARY KEY,
    "決算期" INTEGER NOT NULL,
    "月度" SMALLINT NOT NULL,
    "締め操作" "締め操作" NOT NULL,
    "利用者ID" INTEGER NOT NULL REFERENCES "利用者マスタ" ("利用者ID"),
    "理由" VARCHAR(200),
    "操作日時" TIMESTAMP NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    FOREIGN KEY ("決算期", "月度") REFERENCES "会計期間マスタ" ("決算期", "月度")
);
COMMENT ON TABLE "会計期間履歴データ" IS '締めの申請・取り下げ・承認・差し戻し [append-only]';
COMMENT ON COLUMN "会計期間履歴データ"."ID" IS '連番';
COMMENT ON COLUMN "会計期間履歴データ"."決算期" IS '締めの対象の決算期';
COMMENT ON COLUMN "会計期間履歴データ"."月度" IS '締めの対象の月度';
COMMENT ON COLUMN "会計期間履歴データ"."締め操作" IS '申請、取り下げ、承認、差し戻し';
COMMENT ON COLUMN "会計期間履歴データ"."利用者ID" IS '操作した利用者';
COMMENT ON COLUMN "会計期間履歴データ"."理由" IS '差し戻しの理由';
COMMENT ON COLUMN "会計期間履歴データ"."操作日時" IS '操作した日時';
COMMENT ON COLUMN "会計期間履歴データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "会計期間履歴データ"."作成者" IS '作成した利用者のログイン ID';
