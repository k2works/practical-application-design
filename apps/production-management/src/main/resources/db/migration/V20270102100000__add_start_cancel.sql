-- 誤って記録した着手を取り消す。元の行は変えず、取消の行を足す。
ALTER TYPE "実績区分" ADD VALUE '着手取消';
COMMENT ON COLUMN "工程実績データ"."実績区分" IS '着手、完了、着手取消';
