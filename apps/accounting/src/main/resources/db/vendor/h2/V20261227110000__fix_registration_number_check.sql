-- H2 の TRANSLATE は、置き換え先が空だと文字を削らないため、共通の移行の CHECK は正しい登録番号まで拒否する。
-- H2 だけ、列と制約を作り直す。PostgreSQL の定義は変えない。H2 はメモリ上の DB で、移行の時点で記録はない。
ALTER TABLE "取引先マスタ" DROP COLUMN "適格請求書発行事業者登録番号";
ALTER TABLE "取引先マスタ" ADD COLUMN "適格請求書発行事業者登録番号" VARCHAR(14) AFTER "取引先区分";
ALTER TABLE "取引先マスタ" ADD CONSTRAINT "取引先マスタ_登録番号の形式"
    CHECK (REGEXP_LIKE("適格請求書発行事業者登録番号", '^T[0-9]{13}$'));
COMMENT ON COLUMN "取引先マスタ"."適格請求書発行事業者登録番号" IS 'T と 13 桁の数字';
