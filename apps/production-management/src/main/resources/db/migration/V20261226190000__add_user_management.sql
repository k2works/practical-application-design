-- 停止や役割の変更のときに、ログイン中の端末を切るための版。
ALTER TABLE "利用者マスタ" ADD COLUMN "ログインの版" INTEGER DEFAULT 1 NOT NULL;
COMMENT ON COLUMN "利用者マスタ"."ログインの版" IS '停止、役割の変更、パスワードの設定で進める。ログインしたときの版と違う端末は、使えなくなる';

-- 行の追加と削除も残せるようにする。削除した人は行に残らないので、prodmgmt.operator で受け取る。
CREATE OR REPLACE FUNCTION "変更履歴を残す"() RETURNS TRIGGER LANGUAGE plpgsql AS $$
DECLARE
    old_row JSONB := to_jsonb(OLD) - 'パスワードハッシュ';
    new_row JSONB := to_jsonb(NEW) - 'パスワードハッシュ';
    operator TEXT := coalesce(
        new_row ->> '更新者', nullif(current_setting('prodmgmt.operator', TRUE), ''), old_row ->> '更新者');
BEGIN
    INSERT INTO "変更履歴データ" (
        "テーブル名", "レコードID", "操作種別", "変更日時", "変更者", "変更前データ", "変更後データ", "作成者", "更新者")
    VALUES (
        TG_TABLE_NAME,
        (SELECT string_agg(coalesce(new_row, old_row) ->> k.name, '/' ORDER BY k.position)
           FROM unnest(TG_ARGV) WITH ORDINALITY AS k(name, position)),
        TG_OP, CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo', operator, old_row, new_row, operator, operator);
    RETURN NULL;
END
$$;

-- 役割は、行の追加と削除で割り当てと取り外しを表す。
DROP TRIGGER "TR_利用者役割_変更履歴" ON "利用者役割";
CREATE TRIGGER "TR_利用者役割_変更履歴" AFTER INSERT OR UPDATE OR DELETE ON "利用者役割"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('利用者ID', '役割');
