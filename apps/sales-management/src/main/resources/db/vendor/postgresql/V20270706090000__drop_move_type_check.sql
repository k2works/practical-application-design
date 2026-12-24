-- 入出庫履歴データの「移動区分」の CHECK を外す（引当・引当取消・出庫・製造使用・製造入庫を足すため。US-32。IT24 Bolt 93-2）。
-- 新しい CHECK は、共通の移行で名前を付けて足す。PostgreSQL は、列の CHECK に「表_列_check」の名前を自動で付ける。
ALTER TABLE "入出庫履歴データ" DROP CONSTRAINT IF EXISTS "入出庫履歴データ_移動区分_check";
