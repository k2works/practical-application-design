-- 顧客側の製品コードと、自社の製品の対応（US-03）。
CREATE TABLE "顧客別製品コード" (
    "取引先コード" VARCHAR(20) NOT NULL,
    "顧客側製品コード" VARCHAR(50) NOT NULL,
    "品目コード" VARCHAR(20) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "PK_顧客別製品コード" PRIMARY KEY ("取引先コード", "顧客側製品コード"),
    CONSTRAINT "FK_顧客別製品コード_取引先" FOREIGN KEY ("取引先コード") REFERENCES "取引先マスタ" ("取引先コード"),
    CONSTRAINT "FK_顧客別製品コード_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "CK_顧客別製品コード_顧客側製品コード" CHECK (btrim("顧客側製品コード") <> '')
);
CREATE INDEX "IDX_顧客別製品コード_品目コード" ON "顧客別製品コード" ("品目コード");
COMMENT ON TABLE "顧客別製品コード" IS '顧客側の製品コードと、自社の製品の対応';
COMMENT ON COLUMN "顧客別製品コード"."取引先コード" IS '顧客';
COMMENT ON COLUMN "顧客別製品コード"."顧客側製品コード" IS '顧客が付けている製品コード';
COMMENT ON COLUMN "顧客別製品コード"."品目コード" IS '対応する自社の製品';
COMMENT ON COLUMN "顧客別製品コード"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "顧客別製品コード"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "顧客別製品コード"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "顧客別製品コード"."更新者" IS '最終更新した利用者のログイン ID';

-- 対応の変更は、行の削除と追加で行うので、どちらも履歴に残す。
CREATE TRIGGER "TR_顧客別製品コード_変更履歴" AFTER INSERT OR UPDATE OR DELETE ON "顧客別製品コード"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('取引先コード', '顧客側製品コード');

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('CUSTOMER', '取引先コード（得意先）', 'CUS', 'SEQUENTIAL', 3, 'system', 'system');
