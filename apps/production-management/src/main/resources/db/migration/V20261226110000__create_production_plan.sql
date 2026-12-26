-- 生産計画の版。確定のたびに 1 行と、その明細を足す。

CREATE TABLE "生産計画データ" (
    "ID" SERIAL PRIMARY KEY,
    "対象週開始日" DATE NOT NULL,
    "版番号" INTEGER NOT NULL,
    "確定日時" TIMESTAMP NOT NULL,
    "備考" TEXT,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_生産計画_対象週開始日_版番号" UNIQUE ("対象週開始日", "版番号"),
    CONSTRAINT "CK_生産計画_対象週開始日" CHECK (EXTRACT(ISODOW FROM "対象週開始日") = 1),
    CONSTRAINT "CK_生産計画_版番号" CHECK ("版番号" >= 1)
);
COMMENT ON TABLE "生産計画データ" IS '確定した週の計画の版 [append-only]';
COMMENT ON COLUMN "生産計画データ"."ID" IS '連番';
COMMENT ON COLUMN "生産計画データ"."対象週開始日" IS '対象週の月曜日';
COMMENT ON COLUMN "生産計画データ"."版番号" IS '対象週ごとに 1 から数える';
COMMENT ON COLUMN "生産計画データ"."確定日時" IS '確定した日時（日本時間）。対象週より前でもよい';
COMMENT ON COLUMN "生産計画データ"."備考" IS '備考';
COMMENT ON COLUMN "生産計画データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "生産計画データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "生産計画データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "生産計画データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "計画版明細データ" (
    "ID" SERIAL PRIMARY KEY,
    "計画ID" INTEGER NOT NULL,
    "作業指示明細ID" INTEGER NOT NULL,
    "作業指示番号" VARCHAR(20) NOT NULL,
    "作業指示数" DECIMAL(15,2) NOT NULL,
    "予定日" DATE NOT NULL,
    "設備コード" VARCHAR(20) NOT NULL,
    "段取順" INTEGER NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_計画版明細_計画ID_作業指示明細ID" UNIQUE ("計画ID", "作業指示明細ID"),
    CONSTRAINT "UK_計画版明細_計画ID_設備コード_予定日_段取順" UNIQUE ("計画ID", "設備コード", "予定日", "段取順"),
    CONSTRAINT "FK_計画版明細_計画" FOREIGN KEY ("計画ID") REFERENCES "生産計画データ" ("ID"),
    CONSTRAINT "FK_計画版明細_作業指示明細" FOREIGN KEY ("作業指示明細ID") REFERENCES "作業指示明細データ" ("ID"),
    CONSTRAINT "FK_計画版明細_作業指示" FOREIGN KEY ("作業指示番号") REFERENCES "作業指示データ" ("作業指示番号"),
    CONSTRAINT "FK_計画版明細_設備" FOREIGN KEY ("設備コード") REFERENCES "設備マスタ" ("設備コード"),
    CONSTRAINT "CK_計画版明細_作業指示数" CHECK ("作業指示数" > 0),
    CONSTRAINT "CK_計画版明細_段取順" CHECK ("段取順" >= 1)
);
COMMENT ON TABLE "計画版明細データ" IS '計画の版に載せた工程の写し [append-only]';
COMMENT ON COLUMN "計画版明細データ"."ID" IS '連番';
COMMENT ON COLUMN "計画版明細データ"."計画ID" IS '計画の版';
COMMENT ON COLUMN "計画版明細データ"."作業指示明細ID" IS 'ロットの工程';
COMMENT ON COLUMN "計画版明細データ"."作業指示番号" IS 'ロット番号';
COMMENT ON COLUMN "計画版明細データ"."作業指示数" IS '確定した時点のロットの数量';
COMMENT ON COLUMN "計画版明細データ"."予定日" IS '確定した時点の予定日';
COMMENT ON COLUMN "計画版明細データ"."設備コード" IS '確定した時点の設備';
COMMENT ON COLUMN "計画版明細データ"."段取順" IS '確定した時点の、同じ設備と日の中の順番';
COMMENT ON COLUMN "計画版明細データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "計画版明細データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "計画版明細データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "計画版明細データ"."更新者" IS '最終更新した利用者のログイン ID';
