-- 復元した DB と移行後の DB の整合の確認（インフラ設計 8.3・8.4、ADR-001）。参照だけを行う。
-- 1 件でも不一致があれば、エラーで終わる。
DO $$
DECLARE
    found BIGINT;
BEGIN
    SELECT count(*) INTO found FROM (
        SELECT j."ID" FROM "仕訳" j LEFT JOIN "仕訳貸借明細" m ON m."仕訳ID" = j."ID"
        WHERE j."仕訳状態" = '確定'
        GROUP BY j."ID"
        HAVING coalesce(sum(m."仕訳金額") FILTER (WHERE m."仕訳行貸借区分" = '借方'), 0)
            <> coalesce(sum(m."仕訳金額") FILTER (WHERE m."仕訳行貸借区分" = '貸方'), 0)
    ) unbalanced;
    IF found > 0 THEN
        RAISE EXCEPTION '貸借の一致しない確定仕訳が % 件あります', found;
    END IF;

    -- 月次残高の借方と貸方が、確定した仕訳の明細の合計と一致する。期首残高の仕訳は月初残高に入るので除く。
    SELECT count(*) INTO found FROM (
        SELECT "決算期", "月度", "勘定科目コード", sum(debit) AS debit, sum(credit) AS credit
        FROM (
            SELECT "決算期", "月度", "勘定科目コード", "借方金額" AS debit, "貸方金額" AS credit
            FROM "月次勘定科目残高"
            UNION ALL
            SELECT j."決算期", j."月度", m."勘定科目コード",
                   -CASE WHEN m."仕訳行貸借区分" = '借方' THEN m."仕訳金額" ELSE 0 END,
                   -CASE WHEN m."仕訳行貸借区分" = '貸方' THEN m."仕訳金額" ELSE 0 END
            FROM "仕訳" j JOIN "仕訳貸借明細" m ON m."仕訳ID" = j."ID"
            WHERE j."仕訳状態" = '確定' AND j."仕訳区分" <> '期首残高'
        ) both_sides
        GROUP BY "決算期", "月度", "勘定科目コード"
        HAVING sum(debit) <> 0 OR sum(credit) <> 0
    ) mismatched;
    IF found > 0 THEN
        RAISE EXCEPTION '月次残高と仕訳の合計が一致しない行が % 件あります', found;
    END IF;

    -- 月初残高（年度の最初の月）が、期首残高の仕訳（打ち消しを含む）の合計と一致する。科目の通常の側を正にする。
    SELECT count(*) INTO found FROM (
        SELECT "決算期", "勘定科目コード", "取引先コード", "製品コード"
        FROM (
            SELECT "決算期", "勘定科目コード", "取引先コード", "製品コード", "月初残高" AS amount
            FROM "月次勘定科目残高"
            WHERE "月度" = 1 AND "月初残高" IS NOT NULL
            UNION ALL
            SELECT j."決算期", m."勘定科目コード", coalesce(m."取引先コード", ''), coalesce(m."製品コード", ''),
                   CASE WHEN m."仕訳行貸借区分"::text = a."貸借区分"::text THEN -m."仕訳金額" ELSE m."仕訳金額" END
            FROM "仕訳" j
            JOIN "仕訳貸借明細" m ON m."仕訳ID" = j."ID"
            JOIN "勘定科目マスタ" a ON a."勘定科目コード" = m."勘定科目コード"
            WHERE j."仕訳状態" = '確定' AND j."仕訳区分" = '期首残高'
        ) both_sides
        GROUP BY "決算期", "勘定科目コード", "取引先コード", "製品コード"
        HAVING sum(amount) <> 0
    ) opening_mismatched;
    IF found > 0 THEN
        RAISE EXCEPTION '月初残高と期首残高の仕訳が一致しない行が % 件あります', found;
    END IF;

    -- 仕訳番号は年度ごとに 1 から欠番なく、採番の記録と一致する。ずれると、復元の後に番号が重なる。
    SELECT count(*) INTO found FROM (
        SELECT "決算期"::text AS year, count(*) AS entries, max(split_part("仕訳番号", '-', 3)::integer) AS last
        FROM "仕訳"
        WHERE "仕訳状態" = '確定'
        GROUP BY "決算期"
    ) numbered
    FULL JOIN (
        SELECT "採番キー"::text AS year, "最終番号" AS counted FROM "採番履歴データ" WHERE "採番コード" = 'JOURNAL'
    ) counter USING (year)
    WHERE numbered.entries IS DISTINCT FROM counter.counted OR numbered.last IS DISTINCT FROM counter.counted;
    IF found > 0 THEN
        RAISE EXCEPTION '仕訳番号と採番が一致しない年度が % 件あります', found;
    END IF;

    -- アプリケーション用の利用者は、監査ログを書き換えられない。
    IF has_table_privilege('accounting_app', 'public."監査ログデータ"', 'UPDATE')
        OR has_table_privilege('accounting_app', 'public."監査ログデータ"', 'DELETE') THEN
        RAISE EXCEPTION 'アプリケーション用の利用者が、監査ログを書き換えられます';
    END IF;
    IF NOT has_table_privilege('accounting_app', 'public."監査ログデータ"', 'INSERT') THEN
        RAISE EXCEPTION 'アプリケーション用の利用者が、監査ログに追記できません';
    END IF;
    RAISE NOTICE '整合の確認: 不一致はありません';
END
$$;
