-- 確定した仕訳を、アプリケーションの誤りや直接の SQL からも守る（データモデル 7.5、ADR-002）。
-- H2 にはトリガーを置かず、アプリケーションの条件付きの更新で守る（ADR-009）。

CREATE FUNCTION "確定した仕訳を守る"() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    totals RECORD;
BEGIN
    IF TG_OP = 'INSERT' THEN
        IF NEW."仕訳状態" <> '下書き' THEN
            RAISE EXCEPTION '仕訳は下書きとして登録し、確定は更新で行ってください。' USING ERRCODE = 'restrict_violation';
        END IF;
        RETURN NEW;
    END IF;

    IF OLD."仕訳状態" = '確定' THEN
        RAISE EXCEPTION '確定した仕訳 % は変更も削除もできません。', OLD."仕訳番号" USING ERRCODE = 'restrict_violation';
    END IF;

    IF TG_OP = 'DELETE' THEN
        RETURN OLD;
    END IF;

    IF NEW."仕訳状態" = '確定' THEN
        SELECT coalesce(sum("仕訳金額") FILTER (WHERE "仕訳行貸借区分" = '借方'), 0) AS debit,
               coalesce(sum("仕訳金額") FILTER (WHERE "仕訳行貸借区分" = '貸方'), 0) AS credit
        INTO totals
        FROM "仕訳貸借明細"
        WHERE "仕訳ID" = NEW."ID";

        -- 金額は 1 円以上なので、合計が 0 でなく一致すれば、借方と貸方の明細が 1 件以上ずつある。
        IF totals.debit = 0 OR totals.debit <> totals.credit THEN
            RAISE EXCEPTION '借方 % と貸方 % が一致しないか、明細がないため、確定できません。', totals.debit, totals.credit
                USING ERRCODE = 'check_violation';
        END IF;
    END IF;
    RETURN NEW;
END
$$;
COMMENT ON FUNCTION "確定した仕訳を守る"() IS '下書き以外の登録、確定した仕訳の変更と削除、貸借の一致しない確定を断る';

CREATE TRIGGER "確定した仕訳を守る"
    BEFORE INSERT OR UPDATE OR DELETE ON "仕訳"
    FOR EACH ROW EXECUTE FUNCTION "確定した仕訳を守る"();

-- 確定の途中に明細を変えられないように、親の仕訳の行を押さえてから状態を見る。
-- 下書きの削除に伴う明細の削除では、親の行がもう無いので、そのまま通る。
CREATE FUNCTION "確定した仕訳の明細を守る"() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    parent RECORD;
BEGIN
    FOR parent IN
        SELECT "仕訳番号", "仕訳状態"
        FROM "仕訳"
        WHERE (TG_OP <> 'INSERT' AND "ID" = OLD."仕訳ID")
           OR (TG_OP <> 'DELETE' AND "ID" = NEW."仕訳ID")
        ORDER BY "ID"
        FOR KEY SHARE
    LOOP
        IF parent."仕訳状態" = '確定' THEN
            RAISE EXCEPTION '確定した仕訳 % の明細は変えられません。', parent."仕訳番号"
                USING ERRCODE = 'restrict_violation';
        END IF;
    END LOOP;

    IF TG_OP = 'DELETE' THEN
        RETURN OLD;
    END IF;
    RETURN NEW;
END
$$;
COMMENT ON FUNCTION "確定した仕訳の明細を守る"() IS '確定した仕訳の明細の追加、変更、削除を断る';

CREATE TRIGGER "確定した仕訳の明細を守る"
    BEFORE INSERT OR UPDATE OR DELETE ON "仕訳明細"
    FOR EACH ROW EXECUTE FUNCTION "確定した仕訳の明細を守る"();

CREATE TRIGGER "確定した仕訳の明細を守る"
    BEFORE INSERT OR UPDATE OR DELETE ON "仕訳貸借明細"
    FOR EACH ROW EXECUTE FUNCTION "確定した仕訳の明細を守る"();
