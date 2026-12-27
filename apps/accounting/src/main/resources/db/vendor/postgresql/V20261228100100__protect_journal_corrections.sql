-- 訂正の関係が、仕訳の実態と食い違わないように守る（データモデル 7.5、US-11）。
-- H2 にはトリガーを置かず、アプリケーションの検査と統合テストで守る（ADR-009）。

CREATE FUNCTION "仕訳の訂正を守る"() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM "仕訳" WHERE "ID" = NEW."元仕訳ID" AND "仕訳状態" = '確定' AND "赤伝フラグ" = 0) THEN
        RAISE EXCEPTION '訂正できるのは、赤伝でない確定した仕訳です。' USING ERRCODE = 'check_violation';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM "仕訳" WHERE "ID" = NEW."赤伝仕訳ID" AND "仕訳状態" = '確定' AND "赤伝フラグ" = 1) THEN
        RAISE EXCEPTION '赤伝には、確定した赤伝の仕訳を指定してください。' USING ERRCODE = 'check_violation';
    END IF;

    IF NEW."黒伝仕訳ID" IS NOT NULL AND NOT EXISTS (
            SELECT 1 FROM "仕訳" WHERE "ID" = NEW."黒伝仕訳ID" AND "仕訳状態" = '確定' AND "赤伝フラグ" = 0) THEN
        RAISE EXCEPTION '黒伝には、赤伝でない確定した仕訳を指定してください。' USING ERRCODE = 'check_violation';
    END IF;

    -- 赤伝は、元の仕訳の貸借だけを逆にしたもの。
    IF EXISTS (
        (SELECT "仕訳行番号", CASE "仕訳行貸借区分" WHEN '借方' THEN '貸方' ELSE '借方' END, "勘定科目コード", "仕訳金額",
                "課税取引コード", "消費税率", "控除割合", "取引先コード", "製品コード"
         FROM "仕訳貸借明細" WHERE "仕訳ID" = NEW."元仕訳ID"
         EXCEPT
         SELECT "仕訳行番号", "仕訳行貸借区分"::text, "勘定科目コード", "仕訳金額",
                "課税取引コード", "消費税率", "控除割合", "取引先コード", "製品コード"
         FROM "仕訳貸借明細" WHERE "仕訳ID" = NEW."赤伝仕訳ID")
    ) OR (SELECT count(*) FROM "仕訳貸借明細" WHERE "仕訳ID" = NEW."元仕訳ID")
         <> (SELECT count(*) FROM "仕訳貸借明細" WHERE "仕訳ID" = NEW."赤伝仕訳ID") THEN
        RAISE EXCEPTION '赤伝の内容が、元の仕訳の打ち消しになっていません。' USING ERRCODE = 'check_violation';
    END IF;
    RETURN NEW;
END
$$;

CREATE TRIGGER "仕訳の訂正を守る"
    BEFORE INSERT ON "仕訳訂正データ"
    FOR EACH ROW EXECUTE FUNCTION "仕訳の訂正を守る"();
