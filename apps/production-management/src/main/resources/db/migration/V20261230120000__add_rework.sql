-- 不合格の手直し。仕上の工程に戻した数と、手直しの完了の印。
ALTER TABLE "作業指示明細データ" ADD COLUMN "手直し数" INTEGER DEFAULT 0 NOT NULL;
ALTER TABLE "作業指示明細データ" ADD CONSTRAINT "CK_作業指示明細_手直し数" CHECK ("手直し数" >= 0);
COMMENT ON COLUMN "作業指示明細データ"."手直し数" IS '検査の不合格で、この工程に戻した数。戻していなければ 0';
ALTER TABLE "工程実績データ" ADD COLUMN "手直し" BOOLEAN DEFAULT FALSE NOT NULL;
COMMENT ON COLUMN "工程実績データ"."手直し" IS '手直しの完了。工程の加工数と出来高には足さない';
