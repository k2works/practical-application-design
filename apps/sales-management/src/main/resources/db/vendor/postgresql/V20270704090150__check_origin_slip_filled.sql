-- 古い列を外す前に、すべての行が新しい列に移っていることを確かめる。移っていなければ、ここで移行を止める。
-- 受注ID・出荷ID は Phase 1 では使わないので、空でなければ、移す先がない行がある。
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM "売上データ"
        WHERE ("店頭販売ID" IS NOT NULL AND "発生元の伝票番号" IS NULL)
           OR "受注ID" IS NOT NULL OR "出荷ID" IS NOT NULL) THEN
        RAISE EXCEPTION '売上データの発生元を移せていない行があります。古い列は外しません';
    END IF;
END
$$;