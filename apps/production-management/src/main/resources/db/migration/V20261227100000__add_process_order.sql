-- 工程を、画面から名称と順序で登録できるようにする（US-04）。
ALTER TABLE "工程マスタ"
    ADD COLUMN "順序" INTEGER DEFAULT 1 NOT NULL,
    ADD COLUMN "バージョン" INTEGER DEFAULT 1 NOT NULL,
    ADD CONSTRAINT "CK_工程_工程名" CHECK (btrim("工程名") <> ''),
    ADD CONSTRAINT "CK_工程_順序" CHECK ("順序" BETWEEN 1 AND 999);
COMMENT ON COLUMN "工程マスタ"."順序" IS '画面に並べる順番。同じ値は工程コードの順';
COMMENT ON COLUMN "工程マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "工程実績データ"."段取時間" IS '段取にかかった分。段取のある設備だけ';

UPDATE "工程マスタ" SET "順序" = v."順序"
FROM (VALUES ('PRESS', 10), ('ASM', 20), ('FINISH', 30), ('SHEET', 40)) AS v ("工程コード", "順序")
WHERE "工程マスタ"."工程コード" = v."工程コード";
ALTER TABLE "工程マスタ" ALTER COLUMN "順序" DROP DEFAULT;

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('PROCESS', '工程コード', 'PROC', 'SEQUENTIAL', 3, 'system', 'system');
