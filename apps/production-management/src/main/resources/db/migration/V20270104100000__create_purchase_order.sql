-- 資材の計画発注（US-44）。
CREATE TYPE "資材発注ステータス" AS ENUM ('発注済', '一部入荷', '入荷完了', '取消');

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('PURCHASE', '資材の発注番号', 'PO', 'MONTHLY', 4, 'system', 'system');

CREATE TABLE "資材発注データ" (
    "ID" SERIAL PRIMARY KEY,
    "発注番号" VARCHAR(20) NOT NULL,
    "資材品目コード" VARCHAR(20) NOT NULL,
    "仕入先名" VARCHAR(100) NOT NULL,
    "発注数量" DECIMAL(15,4) NOT NULL,
    "発注日" DATE NOT NULL,
    "納期" DATE NOT NULL,
    "ステータス" "資材発注ステータス" DEFAULT '発注済' NOT NULL,
    "確定要求ID" UUID NOT NULL,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_資材発注_発注番号" UNIQUE ("発注番号"),
    CONSTRAINT "UK_資材発注_確定要求ID" UNIQUE ("確定要求ID"),
    CONSTRAINT "FK_資材発注_資材" FOREIGN KEY ("資材品目コード") REFERENCES "資材マスタ" ("品目コード"),
    CONSTRAINT "CK_資材発注_数量" CHECK ("発注数量" > 0),
    CONSTRAINT "CK_資材発注_納期" CHECK ("納期" >= "発注日")
);
CREATE INDEX "IDX_資材発注_資材品目コード" ON "資材発注データ" ("資材品目コード");
COMMENT ON TABLE "資材発注データ" IS '資材の発注 [no-delete]';
COMMENT ON COLUMN "資材発注データ"."ID" IS '連番';
COMMENT ON COLUMN "資材発注データ"."発注番号" IS 'PO- と年月と連番';
COMMENT ON COLUMN "資材発注データ"."資材品目コード" IS '発注する資材';
COMMENT ON COLUMN "資材発注データ"."仕入先名" IS '発注したときの仕入先の名称';
COMMENT ON COLUMN "資材発注データ"."発注数量" IS '発注する量。単位は資材の単位';
COMMENT ON COLUMN "資材発注データ"."発注日" IS '発注した日';
COMMENT ON COLUMN "資材発注データ"."納期" IS '資材が入る予定の日';
COMMENT ON COLUMN "資材発注データ"."ステータス" IS '発注済、一部入荷、入荷完了、取消';
COMMENT ON COLUMN "資材発注データ"."確定要求ID" IS '同じ画面からの 2 度の登録を防ぐ番号';
COMMENT ON COLUMN "資材発注データ"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "資材発注データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "資材発注データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "資材発注データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "資材発注データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TRIGGER "TR_資材発注_変更履歴" AFTER UPDATE ON "資材発注データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('発注番号');
