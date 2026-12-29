-- 資材の受払の区分（US-45）。区分を足した値は、次の移行から制約に使える。
ALTER TYPE "受払区分" ADD VALUE '入荷';
ALTER TYPE "受払区分" ADD VALUE '払出';
ALTER TYPE "受払区分" ADD VALUE '資材調整';
