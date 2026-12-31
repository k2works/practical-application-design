-- 監査ログを開いたことを残すために、監査操作に「照会」を足す（Bolt 41-1）。
ALTER TYPE "監査操作" ADD VALUE '照会' AFTER '出力';
