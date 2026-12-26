-- EC の注文番号は最大 64 文字（IT28 Bolt 111-2b。k2works さんの承認 2026-12-27）。
-- 引当データの「呼び出し元の番号」（30）と、売上データの「発生元の伝票番号」（20）を 64 文字に広げる。
-- 広げるだけで、値は変えない。2 列を参照するビューはなく、売上データの一意制約（発生元の伝票種別, 発生元の伝票番号）は
-- 型の変更で作り直される。
ALTER TABLE "引当データ" ALTER COLUMN "呼び出し元の番号" SET DATA TYPE VARCHAR(64);
ALTER TABLE "売上データ" ALTER COLUMN "発生元の伝票番号" SET DATA TYPE VARCHAR(64);
