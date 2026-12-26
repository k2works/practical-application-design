-- 棚卸と在庫調整（US-28）。確定するまで在庫は変えない。調整は追記だけにする。
CREATE TYPE "棚卸ステータス" AS ENUM ('発行済', '入力済', '確定');

CREATE TABLE "棚卸データ" (
    "ID" SERIAL PRIMARY KEY,
    "棚卸番号" VARCHAR(20) NOT NULL,
    "棚卸日" DATE NOT NULL,
    "ステータス" "棚卸ステータス" NOT NULL,
    "バージョン" INTEGER DEFAULT 0 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_棚卸_棚卸番号" UNIQUE ("棚卸番号")
);
-- 確定していない棚卸は、1 つだけにする。
CREATE UNIQUE INDEX "UK_棚卸_未確定" ON "棚卸データ" (("ステータス" <> '確定')) WHERE "ステータス" <> '確定';
COMMENT ON TABLE "棚卸データ" IS '実在庫を数える 1 回の棚卸 [no-delete]';
COMMENT ON COLUMN "棚卸データ"."ID" IS '連番';
COMMENT ON COLUMN "棚卸データ"."棚卸番号" IS 'ST-、棚卸日の年月、3 桁の連番';
COMMENT ON COLUMN "棚卸データ"."棚卸日" IS '棚卸を始めた日';
COMMENT ON COLUMN "棚卸データ"."ステータス" IS '発行済、入力済、確定';
COMMENT ON COLUMN "棚卸データ"."バージョン" IS '同時の更新を見つける番号';
COMMENT ON COLUMN "棚卸データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "棚卸データ"."作成者" IS '棚卸を始めた利用者のログイン ID';
COMMENT ON COLUMN "棚卸データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "棚卸データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "棚卸明細データ" (
    "ID" SERIAL PRIMARY KEY,
    "棚卸番号" VARCHAR(20) NOT NULL,
    "棚卸行番号" INTEGER NOT NULL,
    "品目コード" VARCHAR(20) NOT NULL,
    "帳簿数量" DECIMAL(15,2) NOT NULL,
    "実棚数量" DECIMAL(15,2),
    "差異理由" VARCHAR(200) DEFAULT '' NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_棚卸明細_棚卸番号_行" UNIQUE ("棚卸番号", "棚卸行番号"),
    CONSTRAINT "UK_棚卸明細_棚卸番号_品目" UNIQUE ("棚卸番号", "品目コード"),
    CONSTRAINT "FK_棚卸明細_棚卸" FOREIGN KEY ("棚卸番号") REFERENCES "棚卸データ" ("棚卸番号"),
    CONSTRAINT "FK_棚卸明細_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "CK_棚卸明細_数量" CHECK ("実棚数量" >= 0)
);
COMMENT ON TABLE "棚卸明細データ" IS '棚卸の製品ごとの帳簿数と実数 [no-delete]';
COMMENT ON COLUMN "棚卸明細データ"."ID" IS '連番';
COMMENT ON COLUMN "棚卸明細データ"."棚卸番号" IS '棚卸';
COMMENT ON COLUMN "棚卸明細データ"."棚卸行番号" IS '棚卸の中の連番';
COMMENT ON COLUMN "棚卸明細データ"."品目コード" IS '数える製品。ロットは合算する';
COMMENT ON COLUMN "棚卸明細データ"."帳簿数量" IS '棚卸を始めた時点の在庫の数';
COMMENT ON COLUMN "棚卸明細データ"."実棚数量" IS '数えた数。入力するまで空';
COMMENT ON COLUMN "棚卸明細データ"."差異理由" IS '差異があるときは必須';
COMMENT ON COLUMN "棚卸明細データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "棚卸明細データ"."作成者" IS '棚卸を始めた利用者のログイン ID';
COMMENT ON COLUMN "棚卸明細データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "棚卸明細データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "在庫調整データ" (
    "ID" SERIAL PRIMARY KEY,
    "在庫調整番号" VARCHAR(20) NOT NULL,
    "棚卸番号" VARCHAR(20) NOT NULL,
    "品目コード" VARCHAR(20) NOT NULL,
    "調整日" DATE NOT NULL,
    "調整数" DECIMAL(15,2) NOT NULL,
    "理由" VARCHAR(200) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_在庫調整_在庫調整番号" UNIQUE ("在庫調整番号"),
    CONSTRAINT "UK_在庫調整_棚卸番号_品目" UNIQUE ("棚卸番号", "品目コード"),
    CONSTRAINT "FK_在庫調整_棚卸" FOREIGN KEY ("棚卸番号") REFERENCES "棚卸データ" ("棚卸番号"),
    CONSTRAINT "FK_在庫調整_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "CK_在庫調整_調整数" CHECK ("調整数" <> 0),
    CONSTRAINT "CK_在庫調整_理由" CHECK ("理由" <> '')
);
COMMENT ON TABLE "在庫調整データ" IS '棚卸の差異の記録 [append-only]';
COMMENT ON COLUMN "在庫調整データ"."ID" IS '連番';
COMMENT ON COLUMN "在庫調整データ"."在庫調整番号" IS 'AJ-、調整日の年月、4 桁の連番';
COMMENT ON COLUMN "在庫調整データ"."棚卸番号" IS 'もとになった棚卸';
COMMENT ON COLUMN "在庫調整データ"."品目コード" IS '調整した製品';
COMMENT ON COLUMN "在庫調整データ"."調整日" IS '棚卸を確定した日';
COMMENT ON COLUMN "在庫調整データ"."調整数" IS '実棚数量から帳簿数量を引いた数';
COMMENT ON COLUMN "在庫調整データ"."理由" IS '差異の理由';
COMMENT ON COLUMN "在庫調整データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "在庫調整データ"."作成者" IS '確定した利用者のログイン ID';
COMMENT ON COLUMN "在庫調整データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "在庫調整データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TRIGGER "TR_棚卸_変更履歴" AFTER UPDATE ON "棚卸データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('棚卸番号');
CREATE TRIGGER "TR_棚卸明細_変更履歴" AFTER UPDATE ON "棚卸明細データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('棚卸番号', '棚卸行番号');

ALTER TABLE "在庫受払データ" ADD COLUMN "在庫調整ID" INTEGER;
ALTER TABLE "在庫受払データ"
    ADD CONSTRAINT "FK_在庫受払_在庫調整" FOREIGN KEY ("在庫調整ID") REFERENCES "在庫調整データ" ("ID"),
    ADD CONSTRAINT "CK_在庫受払_調整参照" CHECK (("受払区分" = '棚卸調整') = ("在庫調整ID" IS NOT NULL));
COMMENT ON COLUMN "在庫受払データ"."在庫調整ID" IS '棚卸調整のもとになった在庫調整';

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('STOCKTAKING', '棚卸番号', 'ST', 'MONTHLY', 3, 'system', 'system'),
    ('STOCK_ADJUSTMENT', '在庫調整番号', 'AJ', 'MONTHLY', 4, 'system', 'system');
