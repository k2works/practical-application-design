-- 標準工程の、工程ごとの設備候補（US-02）。
CREATE TABLE "工程表設備" (
    "品目コード" VARCHAR(20) NOT NULL,
    "工順" INTEGER NOT NULL,
    "設備コード" VARCHAR(20) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "PK_工程表設備" PRIMARY KEY ("品目コード", "工順", "設備コード"),
    CONSTRAINT "FK_工程表設備_工程表" FOREIGN KEY ("品目コード", "工順") REFERENCES "工程表" ("品目コード", "工順"),
    CONSTRAINT "FK_工程表設備_設備" FOREIGN KEY ("設備コード") REFERENCES "設備マスタ" ("設備コード")
);
CREATE INDEX "IDX_工程表設備_設備コード" ON "工程表設備" ("設備コード");
COMMENT ON TABLE "工程表設備" IS '標準工程の、工程ごとの設備候補';
COMMENT ON COLUMN "工程表設備"."品目コード" IS '製品';
COMMENT ON COLUMN "工程表設備"."工順" IS '工程の順番';
COMMENT ON COLUMN "工程表設備"."設備コード" IS 'その工程で使う設備の候補';
COMMENT ON COLUMN "工程表設備"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "工程表設備"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "工程表設備"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "工程表設備"."更新者" IS '最終更新した利用者のログイン ID';

-- 標準工程の設定は、行の削除と追加で入れ替えるので、どちらも履歴に残す。
DROP TRIGGER "TR_工程表_変更履歴" ON "工程表";
CREATE TRIGGER "TR_工程表_変更履歴" AFTER INSERT OR UPDATE OR DELETE ON "工程表"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('品目コード', '工順');
CREATE TRIGGER "TR_工程表設備_変更履歴" AFTER INSERT OR UPDATE OR DELETE ON "工程表設備"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('品目コード', '工順', '設備コード');
