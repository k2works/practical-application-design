-- 工程実績。書き換えも削除もせず、追記だけにする。
CREATE TYPE "実績区分" AS ENUM ('着手', '完了');

CREATE TABLE "工程実績データ" (
    "ID" SERIAL PRIMARY KEY,
    "実績番号" VARCHAR(20) NOT NULL,
    "作業指示番号" VARCHAR(20) NOT NULL,
    "工順" INTEGER NOT NULL,
    "実績連番" INTEGER NOT NULL,
    "実績区分" "実績区分" NOT NULL,
    "加工数" DECIMAL(15,2),
    "段取時間" INTEGER,
    "発生日時" TIMESTAMP NOT NULL,
    "入力日時" TIMESTAMP NOT NULL,
    "担当者コード" VARCHAR(20) NOT NULL,
    "確定要求ID" UUID NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_工程実績_実績番号" UNIQUE ("実績番号"),
    CONSTRAINT "UK_工程実績_作業指示番号_工順_実績連番" UNIQUE ("作業指示番号", "工順", "実績連番"),
    CONSTRAINT "UK_工程実績_確定要求ID" UNIQUE ("確定要求ID"),
    CONSTRAINT "FK_工程実績_作業指示明細" FOREIGN KEY ("作業指示番号", "工順")
        REFERENCES "作業指示明細データ" ("作業指示番号", "工順"),
    CONSTRAINT "FK_工程実績_担当者" FOREIGN KEY ("担当者コード") REFERENCES "担当者マスタ" ("担当者コード"),
    CONSTRAINT "CK_工程実績_実績連番" CHECK ("実績連番" >= 1),
    CONSTRAINT "CK_工程実績_加工数" CHECK (("実績区分" = '完了') = ("加工数" IS NOT NULL) AND "加工数" >= 0),
    CONSTRAINT "CK_工程実績_段取時間" CHECK ("段取時間" IS NULL OR ("段取時間" >= 0 AND "実績区分" = '完了')),
    CONSTRAINT "CK_工程実績_発生日時" CHECK ("発生日時" <= "入力日時")
);
COMMENT ON TABLE "工程実績データ" IS '工程の着手と完了の記録 [append-only]';
COMMENT ON COLUMN "工程実績データ"."ID" IS '連番';
COMMENT ON COLUMN "工程実績データ"."実績番号" IS 'PR- と年月と 5 桁の連番';
COMMENT ON COLUMN "工程実績データ"."作業指示番号" IS '実績を付けるロット';
COMMENT ON COLUMN "工程実績データ"."工順" IS '実績を付ける工程';
COMMENT ON COLUMN "工程実績データ"."実績連番" IS '同じ工程の中の連番';
COMMENT ON COLUMN "工程実績データ"."実績区分" IS '着手か完了';
COMMENT ON COLUMN "工程実績データ"."加工数" IS '完了した数。着手では空';
COMMENT ON COLUMN "工程実績データ"."段取時間" IS '段取にかかった分。プレス加工だけ';
COMMENT ON COLUMN "工程実績データ"."発生日時" IS '作業した日時（日本時間）';
COMMENT ON COLUMN "工程実績データ"."入力日時" IS '入力した日時（日本時間）';
COMMENT ON COLUMN "工程実績データ"."担当者コード" IS '作業した担当者';
COMMENT ON COLUMN "工程実績データ"."確定要求ID" IS '同じ登録を 2 度受け付けないための番号';
COMMENT ON COLUMN "工程実績データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "工程実績データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "工程実績データ"."更新日時" IS '最終更新日時（日本時間）。追記だけなので、作成日時と同じ';
COMMENT ON COLUMN "工程実績データ"."更新者" IS '最終更新した利用者のログイン ID';

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('PROCESS_RESULT', '実績番号', 'PR', 'MONTHLY', 5, 'system', 'system');
