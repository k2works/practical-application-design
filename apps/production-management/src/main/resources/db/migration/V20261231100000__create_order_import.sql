-- 発注ファイルの取込の記録（US-07、08）。確定した取込だけを追記する。
CREATE TYPE "取込方式" AS ENUM ('全件', '差分のみ');

CREATE TABLE "発注ファイル取込履歴データ" (
    "ID" SERIAL PRIMARY KEY,
    "取込番号" VARCHAR(20) NOT NULL,
    "取引先コード" VARCHAR(20) NOT NULL,
    "ファイル名" VARCHAR(200) NOT NULL,
    "ファイルハッシュ" CHAR(64) NOT NULL,
    "取込方式" "取込方式" NOT NULL,
    "総行数" INTEGER NOT NULL,
    "取込行数" INTEGER NOT NULL,
    "取込要求ID" UUID NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_発注ファイル取込_取込番号" UNIQUE ("取込番号"),
    CONSTRAINT "UK_発注ファイル取込_取引先コード_ハッシュ" UNIQUE ("取引先コード", "ファイルハッシュ"),
    CONSTRAINT "UK_発注ファイル取込_取込要求ID" UNIQUE ("取込要求ID"),
    CONSTRAINT "FK_発注ファイル取込_取引先" FOREIGN KEY ("取引先コード") REFERENCES "取引先マスタ" ("取引先コード"),
    CONSTRAINT "CK_発注ファイル取込_行数" CHECK ("取込行数" BETWEEN 1 AND "総行数")
);
COMMENT ON TABLE "発注ファイル取込履歴データ" IS '発注ファイルの取込の記録 [append-only]';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."ID" IS '連番';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."取込番号" IS 'IM-、取込日の年月、4 桁の連番';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."取引先コード" IS '顧客';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."ファイル名" IS '記録用。二重取込の判定には使わない';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."ファイルハッシュ" IS 'ファイル内容の SHA-256';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."取込方式" IS '全件か、差分のみ';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."総行数" IS 'ファイルの明細の行数';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."取込行数" IS '受注明細にした行数';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."取込要求ID" IS '確定の冪等キー';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."作成日時" IS '取込の日時（日本時間）';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."作成者" IS '取り込んだ利用者のログイン ID';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "発注ファイル取込履歴データ"."更新者" IS '最終更新した利用者のログイン ID';

ALTER TABLE "受注データ" ADD COLUMN "取込履歴ID" INTEGER;
ALTER TABLE "受注データ" ADD CONSTRAINT "UK_受注_取込履歴ID" UNIQUE ("取込履歴ID");
ALTER TABLE "受注データ" ADD CONSTRAINT "FK_受注_取込履歴" FOREIGN KEY ("取込履歴ID")
    REFERENCES "発注ファイル取込履歴データ" ("ID");
COMMENT ON COLUMN "受注データ"."取込履歴ID" IS '発注ファイルから取り込んだ受注だけが持つ';

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('IMPORT', '取込番号', 'IM', 'MONTHLY', 4, 'system', 'system');
