-- 資材と、製品の資材の構成（US-43）。資材は品目マスタに持ち、調達の条件を足す。
INSERT INTO "単位マスタ" ("単位コード", "単位記号", "単位名", "作成者", "更新者") VALUES
    ('KG', 'kg', 'キログラム', 'system', 'system'),
    ('M', 'm', 'メートル', 'system', 'system'),
    ('SHT', '枚', '枚', 'system', 'system');

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('MATERIAL', '品目コード（資材）', 'MAT', 'SEQUENTIAL', 4, 'system', 'system');

CREATE TABLE "資材マスタ" (
    "品目コード" VARCHAR(20) PRIMARY KEY,
    "調達日数" INTEGER NOT NULL,
    "仕入先名" VARCHAR(100) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_資材_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "CK_資材_調達日数" CHECK ("調達日数" BETWEEN 0 AND 365),
    CONSTRAINT "CK_資材_仕入先名" CHECK (btrim("仕入先名") <> '')
);
COMMENT ON TABLE "資材マスタ" IS '資材の調達の条件 [no-delete]';
COMMENT ON COLUMN "資材マスタ"."品目コード" IS '資材の品目コード';
COMMENT ON COLUMN "資材マスタ"."調達日数" IS '発注してから届くまでの日数';
COMMENT ON COLUMN "資材マスタ"."仕入先名" IS '仕入先の名称';
COMMENT ON COLUMN "資材マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "資材マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "資材マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "資材マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TRIGGER "TR_資材_変更履歴" AFTER UPDATE ON "資材マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('品目コード');

CREATE TABLE "部品構成表" (
    "品目コード" VARCHAR(20) NOT NULL,
    "工程コード" VARCHAR(20) NOT NULL,
    "資材品目コード" VARCHAR(20) NOT NULL,
    "使用量" DECIMAL(15,4) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "PK_部品構成表" PRIMARY KEY ("品目コード", "工程コード", "資材品目コード"),
    CONSTRAINT "FK_部品構成表_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "FK_部品構成表_工程" FOREIGN KEY ("工程コード") REFERENCES "工程マスタ" ("工程コード"),
    CONSTRAINT "FK_部品構成表_資材" FOREIGN KEY ("資材品目コード") REFERENCES "資材マスタ" ("品目コード"),
    CONSTRAINT "CK_部品構成表_使用量" CHECK ("使用量" > 0)
);
CREATE INDEX "IDX_部品構成表_資材品目コード" ON "部品構成表" ("資材品目コード");
COMMENT ON TABLE "部品構成表" IS '製品 1 個を作るのに使う資材。工程ごとに持つ';
COMMENT ON COLUMN "部品構成表"."品目コード" IS '製品の品目コード';
COMMENT ON COLUMN "部品構成表"."工程コード" IS '資材を使う工程';
COMMENT ON COLUMN "部品構成表"."資材品目コード" IS '使う資材';
COMMENT ON COLUMN "部品構成表"."使用量" IS '製品 1 個あたりの量。単位は資材の単位';
COMMENT ON COLUMN "部品構成表"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "部品構成表"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "部品構成表"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "部品構成表"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TRIGGER "TR_部品構成表_変更履歴" AFTER INSERT OR UPDATE OR DELETE ON "部品構成表"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('品目コード', '工程コード', '資材品目コード');
