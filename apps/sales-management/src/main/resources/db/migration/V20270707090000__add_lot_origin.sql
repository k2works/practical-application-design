-- 在庫ロットの「入荷 ID」を、由来の伝票の種別と番号に直す 1 段目（補充入庫。US-31。IT24 Bolt 94-1。ADR-016 と同じ 3 段）。
-- 列を足し、今ある行（すべて入荷から作られたロット）を埋め、必須にして一意にする。古い列は、ベンダーごとの移行で外す。
ALTER TABLE "在庫ロット" ADD COLUMN "由来の伝票種別" VARCHAR(10);
ALTER TABLE "在庫ロット" ADD COLUMN "由来の伝票番号" VARCHAR(20);
UPDATE "在庫ロット" SET
    "由来の伝票種別" = '入荷',
    "由来の伝票番号" = (SELECT a."入荷番号" FROM "入荷データ" a WHERE a."ID" = "在庫ロット"."入荷ID");
ALTER TABLE "在庫ロット" ALTER COLUMN "由来の伝票種別" SET NOT NULL;
ALTER TABLE "在庫ロット" ALTER COLUMN "由来の伝票番号" SET NOT NULL;
ALTER TABLE "在庫ロット" ADD CONSTRAINT "在庫ロット_由来の一意" UNIQUE ("由来の伝票種別", "由来の伝票番号");
COMMENT ON COLUMN "在庫ロット"."由来の伝票種別" IS 'このロットを作った伝票の種別（入荷、完成入庫）';
COMMENT ON COLUMN "在庫ロット"."由来の伝票番号" IS 'このロットを作った伝票の番号';
