-- 更新の前後の値を、同じトランザクションで変更履歴データに残す。引数は、その表の行を指す列。

CREATE FUNCTION "変更履歴を残す"() RETURNS TRIGGER LANGUAGE plpgsql AS $$
DECLARE
    old_row JSONB := to_jsonb(OLD) - 'パスワードハッシュ';
    new_row JSONB := to_jsonb(NEW) - 'パスワードハッシュ';
BEGIN
    INSERT INTO "変更履歴データ" (
        "テーブル名", "レコードID", "操作種別", "変更日時", "変更者", "変更前データ", "変更後データ", "作成者", "更新者")
    VALUES (
        TG_TABLE_NAME,
        (SELECT string_agg(new_row ->> k.name, '/' ORDER BY k.position)
           FROM unnest(TG_ARGV) WITH ORDINALITY AS k(name, position)),
        TG_OP, CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo', NEW."更新者", old_row, new_row, NEW."更新者", NEW."更新者");
    RETURN NULL;
END
$$;

-- 更新を許す表を足したら、ここと同じトリガーを付ける。採番履歴データは、最後の番号を持つだけなので対象にしない。
CREATE TRIGGER "TR_部門_変更履歴" AFTER UPDATE ON "部門マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('部門コード');
CREATE TRIGGER "TR_担当者_変更履歴" AFTER UPDATE ON "担当者マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('担当者コード');
CREATE TRIGGER "TR_利用者_変更履歴" AFTER UPDATE ON "利用者マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('ログインID');
CREATE TRIGGER "TR_利用者役割_変更履歴" AFTER UPDATE ON "利用者役割"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('利用者ID', '役割');
CREATE TRIGGER "TR_単位_変更履歴" AFTER UPDATE ON "単位マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('単位コード');
CREATE TRIGGER "TR_品目_変更履歴" AFTER UPDATE ON "品目マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('品目コード');
CREATE TRIGGER "TR_採番_変更履歴" AFTER UPDATE ON "採番マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('採番コード');
CREATE TRIGGER "TR_取引先_変更履歴" AFTER UPDATE ON "取引先マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('取引先コード');
CREATE TRIGGER "TR_納品先_変更履歴" AFTER UPDATE ON "納品先マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('取引先コード', '納品先番号');
CREATE TRIGGER "TR_顧客_変更履歴" AFTER UPDATE ON "顧客マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('取引先コード');
CREATE TRIGGER "TR_受注_変更履歴" AFTER UPDATE ON "受注データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('受注番号');
CREATE TRIGGER "TR_受注明細_変更履歴" AFTER UPDATE ON "受注明細データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('受注番号', '受注行番号');
CREATE TRIGGER "TR_場所_変更履歴" AFTER UPDATE ON "場所マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('場所コード');
CREATE TRIGGER "TR_工程_変更履歴" AFTER UPDATE ON "工程マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('工程コード');
CREATE TRIGGER "TR_設備_変更履歴" AFTER UPDATE ON "設備マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('設備コード');
CREATE TRIGGER "TR_金型_変更履歴" AFTER UPDATE ON "金型マスタ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('金型コード');
CREATE TRIGGER "TR_工程表_変更履歴" AFTER UPDATE ON "工程表"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('品目コード', '工順');
CREATE TRIGGER "TR_作業指示_変更履歴" AFTER UPDATE ON "作業指示データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('作業指示番号');
CREATE TRIGGER "TR_作業指示明細_変更履歴" AFTER UPDATE ON "作業指示明細データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('作業指示番号', '工順');
CREATE TRIGGER "TR_作業指示受注対応_変更履歴" AFTER UPDATE ON "作業指示受注対応データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('作業指示番号', '受注明細ID');
