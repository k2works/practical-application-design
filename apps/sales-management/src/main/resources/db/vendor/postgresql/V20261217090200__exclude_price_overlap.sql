-- 同じ商品・販路で、価格の適用期間が重ならないことを DB でも守る（データモデル 4.3、US-02）。
-- 終了日がない行は、いつまでも続く。H2 は排他制約を持たないので、ドメインで守る。
CREATE EXTENSION IF NOT EXISTS btree_gist;

ALTER TABLE "販路別販売単価" ADD CONSTRAINT "販路別販売単価_期間の重なり" EXCLUDE USING gist (
    "商品コード" WITH =,
    "販路" WITH =,
    daterange("適用開始日", COALESCE("適用終了日" + 1, 'infinity'::date), '[)') WITH &&);
