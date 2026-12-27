-- 下書きの削除を監査に残すために、監査操作に「削除」を足す（Bolt 20-1）。
-- H2 は型の値を足せないので、列を一度文字列にして、型を作り直す。
ALTER TABLE "監査ログデータ" ALTER COLUMN "操作" SET DATA TYPE VARCHAR(20);
DROP DOMAIN "監査操作";
CREATE DOMAIN "監査操作" AS ENUM ('登録', '変更', '無効化', '削除', '確定', '訂正', '取込', '取込取消', '締め申請', '締め取り下げ', '締め承認', '締め差し戻し', '残高再作成', '出力', '権限変更', 'ログイン成功', 'ログイン失敗', '拒否');
ALTER TABLE "監査ログデータ" ALTER COLUMN "操作" SET DATA TYPE "監査操作";
