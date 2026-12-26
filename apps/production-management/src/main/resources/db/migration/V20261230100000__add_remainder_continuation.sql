-- 一部完了の残数を、同じロットで続行する印。追加の完了を登録すると外す。

ALTER TABLE "作業指示明細データ" ADD COLUMN "残数続行" BOOLEAN DEFAULT FALSE NOT NULL;

COMMENT ON COLUMN "作業指示明細データ"."残数続行" IS '残数を同じロットで続行していて、追加の完了を待つ';
