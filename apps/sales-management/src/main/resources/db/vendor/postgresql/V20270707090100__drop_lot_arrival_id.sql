-- 在庫ロットの「入荷 ID」（外部キーと一意制約ごと）と、「在庫区分」の CHECK を外す（IT24 Bolt 94-1）。
-- 新しい CHECK は、共通の移行で名前を付けて足す。PostgreSQL は、列の CHECK に「表_列_check」の名前を自動で付ける。
ALTER TABLE "在庫ロット" DROP COLUMN "入荷ID";
ALTER TABLE "在庫ロット" DROP CONSTRAINT IF EXISTS "在庫ロット_在庫区分_check";
