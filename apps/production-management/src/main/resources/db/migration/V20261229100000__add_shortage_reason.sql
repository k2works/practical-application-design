-- 加工数が予定より少ない完了の、理由。
CREATE TYPE "不足理由" AS ENUM ('不良', '材料不足', 'その他');

ALTER TABLE "工程実績データ" ADD COLUMN "不足理由" "不足理由";
ALTER TABLE "工程実績データ" ADD CONSTRAINT "CK_工程実績_不足理由" CHECK ("不足理由" IS NULL OR "実績区分" = '完了');

COMMENT ON COLUMN "工程実績データ"."不足理由" IS '加工数が予定より少ないときの理由';
