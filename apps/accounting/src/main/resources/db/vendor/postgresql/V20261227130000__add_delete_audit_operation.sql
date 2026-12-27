-- 下書きの削除を監査に残すために、監査操作に「削除」を足す（Bolt 20-1）。
ALTER TYPE "監査操作" ADD VALUE '削除' AFTER '無効化';
