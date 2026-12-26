-- ロットを作る操作を送り直しても、同じロットを 2 つ作らないようにする。前からあるロットは NULL のまま。
ALTER TABLE "作業指示データ"
    ADD COLUMN "作成要求ID" UUID,
    ADD CONSTRAINT "UK_作業指示_作成要求ID" UNIQUE ("作成要求ID");

COMMENT ON COLUMN "作業指示データ"."作成要求ID" IS '同じロットを 2 度作らないための番号';
