-- 権限のない要求を拒否した記録（US-25）。H2 は列挙の値を足せないので、型を作り直す。
ALTER TABLE "監査ログデータ" ALTER COLUMN "操作" SET DATA TYPE VARCHAR(20);
ALTER TABLE "監査対象設定" ALTER COLUMN "操作" SET DATA TYPE VARCHAR(20);
DROP DOMAIN "監査操作";
CREATE DOMAIN "監査操作" AS ENUM ('閲覧', '登録', '更新', '取消', '価格変更', '権限変更', 'ログイン成功', 'ログイン失敗', '拒否');
ALTER TABLE "監査ログデータ" ALTER COLUMN "操作" SET DATA TYPE "監査操作";
ALTER TABLE "監査対象設定" ALTER COLUMN "操作" SET DATA TYPE "監査操作";
