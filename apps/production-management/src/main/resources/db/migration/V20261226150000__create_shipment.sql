-- 出荷と出荷明細（データモデル 8.5）。

CREATE TYPE "出荷ステータス" AS ENUM ('出荷指示', '出荷済', '納品済', '取消');

CREATE TABLE "出荷データ" (
    "ID" SERIAL PRIMARY KEY,
    "出荷番号" VARCHAR(20) NOT NULL,
    "取引先コード" VARCHAR(20) NOT NULL,
    "納品先番号" INTEGER NOT NULL,
    "出荷予定日" DATE NOT NULL,
    "出荷日" DATE,
    "納品日" DATE,
    "ステータス" "出荷ステータス" DEFAULT '出荷指示' NOT NULL,
    "遅延理由" VARCHAR(200),
    "指示要求ID" UUID,
    "納品要求ID" UUID,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_出荷_出荷番号" UNIQUE ("出荷番号"),
    CONSTRAINT "UK_出荷_指示要求ID" UNIQUE ("指示要求ID"),
    CONSTRAINT "UK_出荷_納品要求ID" UNIQUE ("納品要求ID"),
    CONSTRAINT "FK_出荷_納品先" FOREIGN KEY ("取引先コード", "納品先番号")
        REFERENCES "納品先マスタ" ("取引先コード", "納品先番号"),
    CONSTRAINT "CK_出荷_要求ID" CHECK ("指示要求ID" IS NOT NULL OR "納品要求ID" IS NOT NULL),
    CONSTRAINT "CK_出荷_日付" CHECK (CASE "ステータス"
        WHEN '出荷指示' THEN "出荷日" IS NULL AND "納品日" IS NULL
        WHEN '出荷済' THEN "出荷日" IS NOT NULL AND "納品日" IS NULL
        WHEN '納品済' THEN "出荷日" IS NOT NULL AND "納品日" IS NOT NULL AND "納品日" >= "出荷日"
            AND "納品要求ID" IS NOT NULL
        WHEN '取消' THEN "出荷日" IS NULL AND "納品日" IS NULL
    END)
);
CREATE INDEX "IDX_出荷_ステータス_出荷予定日" ON "出荷データ" ("ステータス", "出荷予定日");
COMMENT ON TABLE "出荷データ" IS '同じ納品先へ同じ日に送る、ひとまとまりの出荷 [no-delete]';
COMMENT ON COLUMN "出荷データ"."ID" IS '連番';
COMMENT ON COLUMN "出荷データ"."出荷番号" IS 'SH-、出荷を指示した年月、4 桁の連番。納品書番号を兼ねる';
COMMENT ON COLUMN "出荷データ"."取引先コード" IS '送る先の顧客';
COMMENT ON COLUMN "出荷データ"."納品先番号" IS '送る先の納品先';
COMMENT ON COLUMN "出荷データ"."出荷予定日" IS '出荷指示で決めた出荷の日';
COMMENT ON COLUMN "出荷データ"."出荷日" IS '実際に出荷した日';
COMMENT ON COLUMN "出荷データ"."納品日" IS '実際に納品した日';
COMMENT ON COLUMN "出荷データ"."ステータス" IS '出荷の状態';
COMMENT ON COLUMN "出荷データ"."遅延理由" IS '納期を過ぎて納品したときの理由';
COMMENT ON COLUMN "出荷データ"."指示要求ID" IS '同じ出荷指示を 2 度受け付けないための番号';
COMMENT ON COLUMN "出荷データ"."納品要求ID" IS '同じ納品実績を 2 度受け付けないための番号';
COMMENT ON COLUMN "出荷データ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "出荷データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "出荷データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "出荷データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "出荷データ"."更新者" IS '最終更新した利用者のログイン ID';
CREATE TRIGGER "TR_出荷_変更履歴" AFTER UPDATE ON "出荷データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('出荷番号');

CREATE TABLE "出荷明細データ" (
    "ID" SERIAL PRIMARY KEY,
    "出荷番号" VARCHAR(20) NOT NULL,
    "出荷行番号" INTEGER NOT NULL,
    "受注明細ID" INTEGER NOT NULL,
    "受注引当ID" INTEGER NOT NULL,
    "品目コード" VARCHAR(20) NOT NULL,
    "指示数量" DECIMAL(15,2) NOT NULL,
    "実績数量" DECIMAL(15,2),
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_出荷明細_出荷番号_出荷行番号" UNIQUE ("出荷番号", "出荷行番号"),
    CONSTRAINT "FK_出荷明細_出荷" FOREIGN KEY ("出荷番号") REFERENCES "出荷データ" ("出荷番号"),
    CONSTRAINT "FK_出荷明細_受注明細" FOREIGN KEY ("受注明細ID") REFERENCES "受注明細データ" ("ID"),
    CONSTRAINT "FK_出荷明細_受注引当" FOREIGN KEY ("受注引当ID") REFERENCES "受注引当データ" ("ID"),
    CONSTRAINT "FK_出荷明細_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "CK_出荷明細_出荷行番号" CHECK ("出荷行番号" >= 1),
    CONSTRAINT "CK_出荷明細_指示数量" CHECK ("指示数量" > 0),
    CONSTRAINT "CK_出荷明細_実績数量" CHECK ("実績数量" BETWEEN 0 AND "指示数量")
);
CREATE INDEX "IDX_出荷明細_受注明細ID" ON "出荷明細データ" ("受注明細ID");
CREATE INDEX "IDX_出荷明細_受注引当ID" ON "出荷明細データ" ("受注引当ID");
COMMENT ON TABLE "出荷明細データ" IS '出荷する受注明細と引当の組 [no-delete]';
COMMENT ON COLUMN "出荷明細データ"."ID" IS '連番';
COMMENT ON COLUMN "出荷明細データ"."出荷番号" IS '出荷';
COMMENT ON COLUMN "出荷明細データ"."出荷行番号" IS '出荷の中で 1 から数える';
COMMENT ON COLUMN "出荷明細データ"."受注明細ID" IS '出荷する受注明細';
COMMENT ON COLUMN "出荷明細データ"."受注引当ID" IS '出荷する在庫の引当';
COMMENT ON COLUMN "出荷明細データ"."品目コード" IS '出荷する製品';
COMMENT ON COLUMN "出荷明細データ"."指示数量" IS '出荷を指示した数';
COMMENT ON COLUMN "出荷明細データ"."実績数量" IS '実際に納品した数。納品実績を登録するまで空';
COMMENT ON COLUMN "出荷明細データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "出荷明細データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "出荷明細データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "出荷明細データ"."更新者" IS '最終更新した利用者のログイン ID';
CREATE TRIGGER "TR_出荷明細_変更履歴" AFTER UPDATE ON "出荷明細データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('ID');

ALTER TABLE "在庫受払データ"
    ADD COLUMN "出荷明細ID" INTEGER,
    ADD CONSTRAINT "UK_在庫受払_出荷明細ID" UNIQUE ("出荷明細ID"),
    ADD CONSTRAINT "FK_在庫受払_出荷明細" FOREIGN KEY ("出荷明細ID") REFERENCES "出荷明細データ" ("ID"),
    ADD CONSTRAINT "CK_在庫受払_出荷明細" CHECK (("受払区分" = '出荷') = ("出荷明細ID" IS NOT NULL));
COMMENT ON COLUMN "在庫受払データ"."出荷明細ID" IS '出荷のもとになった出荷明細。1 つの出荷明細から払い出すのは 1 度だけ';

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('SHIPMENT', '出荷番号', 'SH', 'MONTHLY', 4, 'system', 'system');
