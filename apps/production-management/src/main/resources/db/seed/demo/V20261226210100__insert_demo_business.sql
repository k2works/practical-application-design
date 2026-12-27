-- 手元とデモ環境だけに入れる、架空の業務データ。事例の業務（卸売 2 社の月次依頼と、X 社の週次発注）を再現する。
-- 起動した日を基準に日付を決めるので、いつ開いても、今日の作業と、これから操作できるデータがある。

-- 今日から数えた稼働日。今日は曜日によらず 0 とし、ほかは土日を除く。
-- demo.today は、ほかの曜日で試すテストだけが決める。
CREATE FUNCTION pg_temp.day(n INTEGER) RETURNS DATE LANGUAGE sql AS $$
    SELECT CASE WHEN n = 0 THEN today ELSE (
        SELECT d FROM (SELECT today + i * sign(n)::INTEGER AS d FROM generate_series(1, 90) AS i) AS c
        WHERE extract(ISODOW FROM d) < 6 ORDER BY abs(d - today) OFFSET abs(n) - 1 LIMIT 1) END
    FROM (SELECT COALESCE(NULLIF(current_setting('demo.today', TRUE), ''), (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo')::DATE::TEXT)::DATE AS today) AS t
$$;

-- 今週の月曜から数えた日。
CREATE FUNCTION pg_temp.week_day(n INTEGER) RETURNS DATE LANGUAGE sql AS $$
    SELECT date_trunc('week', pg_temp.day(0))::DATE + n
$$;

-- 1 行が、1 つの受注明細と、それを作るロット。進み具合は、先の段階ほど右の日付まで埋まる。
CREATE TEMPORARY TABLE scenario (
    line_id INTEGER PRIMARY KEY, order_key INTEGER, line_no INTEGER, customer TEXT, product TEXT, quantity INTEGER,
    ordered DATE, due DATE, stage TEXT, lot_date DATE, press DATE, assembly DATE, finish DATE, press_machine TEXT,
    inspected DATE, instructed DATE, shipped DATE, delivered DATE, plan_version INTEGER);

INSERT INTO scenario VALUES
    -- 納品済。1 件目は期日どおり、2 件目は納期に 1 日遅れた。
    (1, 1, 1, 'CUS-001', 'PROD-0001', 300, pg_temp.day(-30), pg_temp.day(-4), '納品済', pg_temp.day(-20),
        pg_temp.day(-12), pg_temp.day(-11), pg_temp.day(-10), 'PRESS-01', pg_temp.day(-9), pg_temp.day(-8), pg_temp.day(-6), pg_temp.day(-5), 1),
    (2, 1, 2, 'CUS-001', 'PROD-0003', 500, pg_temp.day(-30), pg_temp.day(-6), '納品済', pg_temp.day(-20),
        pg_temp.day(-11), pg_temp.day(-10), pg_temp.day(-9), 'PRESS-02', pg_temp.day(-8), pg_temp.day(-7), pg_temp.day(-6), pg_temp.day(-5), 1),
    -- X 社の先週の発注。月曜に受け、7 日後の納期に間に合わせた。確定済みの計画に割り込んだので、計画は第 2 版になった。
    (3, 2, 1, 'CUS-003', 'PROD-0006', 60, pg_temp.week_day(-7), pg_temp.week_day(0), '納品済', pg_temp.week_day(-7),
        pg_temp.week_day(-6), pg_temp.week_day(-6), pg_temp.week_day(-5), 'PRESS-01', pg_temp.week_day(-5), pg_temp.week_day(-5), pg_temp.week_day(-4), pg_temp.week_day(-3), 2),
    -- 出荷を指示し、納品実績の登録を待つ。
    (4, 3, 1, 'CUS-002', 'PROD-0004', 200, pg_temp.day(-28), pg_temp.day(3), '出荷指示済', pg_temp.day(-18),
        pg_temp.day(-8), pg_temp.day(-7), pg_temp.day(-6), 'PRESS-01', pg_temp.day(-5), pg_temp.day(-2), NULL, NULL, 1),
    -- 検査に合格して引当済。5 は余裕があり、6 は今日出荷しても納期を過ぎるので警告が出る。
    (5, 4, 1, 'CUS-001', 'PROD-0005', 240, pg_temp.day(-26), pg_temp.day(6), '引当済', pg_temp.day(-16),
        pg_temp.day(-7), pg_temp.day(-6), pg_temp.day(-5), 'PRESS-02', pg_temp.day(-4), NULL, NULL, NULL, 1),
    (6, 3, 2, 'CUS-002', 'PROD-0001', 150, pg_temp.day(-28), pg_temp.day(0), '引当済', pg_temp.day(-16),
        pg_temp.day(-6), pg_temp.day(-5), pg_temp.day(-4), 'PRESS-01', pg_temp.day(-3), NULL, NULL, NULL, 1),
    -- 3 つの工程が終わり、検査を待つ。
    (7, 4, 2, 'CUS-001', 'PROD-0002', 120, pg_temp.day(-26), pg_temp.day(5), '生産', pg_temp.day(-15),
        pg_temp.day(-3), pg_temp.day(-2), pg_temp.day(-1), 'PRESS-01', NULL, NULL, NULL, NULL, 1),
    (8, 5, 1, 'CUS-002', 'PROD-0003', 400, pg_temp.day(-24), pg_temp.day(6), '生産', pg_temp.day(-14),
        pg_temp.day(-4), pg_temp.day(-2), pg_temp.day(-1), 'PRESS-02', NULL, NULL, NULL, NULL, 1),
    -- 仕掛。9 は今日が製品仕上、10 は今日が製品部品組付。
    (9, 5, 2, 'CUS-002', 'PROD-0005', 200, pg_temp.day(-24), pg_temp.day(7), '生産', pg_temp.day(-14),
        pg_temp.day(-2), pg_temp.day(-1), pg_temp.day(0), 'PRESS-02', NULL, NULL, NULL, NULL, 1),
    (10, 4, 3, 'CUS-001', 'PROD-0001', 300, pg_temp.day(-26), pg_temp.day(8), '生産', pg_temp.day(-14),
        pg_temp.day(-1), pg_temp.day(0), pg_temp.day(1), 'PRESS-01', NULL, NULL, NULL, NULL, 1),
    -- 指示済。11 と 12 は今日がプレス加工、13 は次の稼働日から始める。
    (11, 6, 1, 'CUS-001', 'PROD-0004', 180, pg_temp.day(-18), pg_temp.day(9), '生産', pg_temp.day(-10),
        pg_temp.day(0), pg_temp.day(1), pg_temp.day(2), 'PRESS-01', NULL, NULL, NULL, NULL, 1),
    (12, 7, 1, 'CUS-002', 'PROD-0002', 100, pg_temp.day(-18), pg_temp.day(10), '生産', pg_temp.day(-10),
        pg_temp.day(0), pg_temp.day(1), pg_temp.day(2), 'PRESS-02', NULL, NULL, NULL, NULL, 1),
    (13, 6, 2, 'CUS-001', 'PROD-0003', 350, pg_temp.day(-18), pg_temp.day(12), '生産', pg_temp.day(-10),
        pg_temp.day(1), pg_temp.day(2), pg_temp.day(3), 'PRESS-01', NULL, NULL, NULL, NULL, 1),
    -- 計画。14 は来週の予定を決めてあり、確定できる。15 は予定がまだない。
    (14, 7, 2, 'CUS-002', 'PROD-0001', 250, pg_temp.day(-18), pg_temp.week_day(18), '計画', pg_temp.day(-3),
        pg_temp.week_day(9), pg_temp.week_day(10), pg_temp.week_day(11), 'PRESS-02', NULL, NULL, NULL, NULL, NULL),
    (15, 6, 3, 'CUS-001', 'PROD-0005', 220, pg_temp.day(-18), pg_temp.week_day(21), '計画', pg_temp.day(-3),
        NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    -- 受注済。まだロットがなく、不足数に出る。16 と 17 は X 社の今週の発注で、小ロットで納期が短い。
    (16, 8, 1, 'CUS-003', 'PROD-0006', 80, pg_temp.week_day(0), pg_temp.week_day(7), '受注済',
        NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    (17, 8, 2, 'CUS-003', 'PROD-0007', 50, pg_temp.week_day(0), pg_temp.week_day(7), '受注済',
        NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    (18, 9, 1, 'CUS-001', 'PROD-0001', 280, pg_temp.day(-2), pg_temp.week_day(28), '受注済',
        NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    (19, 9, 2, 'CUS-001', 'PROD-0003', 450, pg_temp.day(-2), pg_temp.week_day(30), '受注済',
        NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    (20, 10, 1, 'CUS-002', 'PROD-0002', 90, pg_temp.day(-1), pg_temp.week_day(31), '受注済',
        NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    -- 板金加工製品。受注だけを扱い、ロットは作らない。
    (21, 10, 2, 'CUS-002', 'PROD-0008', 4, pg_temp.day(-1), pg_temp.week_day(35), '受注済',
        NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);

-- 番号は、画面から登録したときと同じ形にする。
CREATE TEMPORARY TABLE numbered AS
SELECT s.*, o.order_code,
       CASE WHEN s.lot_date IS NOT NULL THEN 'LT-' || to_char(s.lot_date, 'YYYYMMDD') || '-'
           || lpad((row_number() OVER (PARTITION BY s.lot_date ORDER BY s.line_id))::TEXT, 3, '0') END AS lot_code,
       CASE WHEN s.inspected IS NOT NULL THEN 'IN-' || to_char(s.inspected, 'YYYYMM') || '-'
           || lpad((row_number() OVER (PARTITION BY to_char(s.inspected, 'YYYYMM') ORDER BY s.inspected, s.line_id))::TEXT, 4, '0')
           END AS inspection_code,
       CASE WHEN s.instructed IS NOT NULL THEN 'SH-' || to_char(s.instructed, 'YYYYMM') || '-'
           || lpad((row_number() OVER (PARTITION BY to_char(s.instructed, 'YYYYMM') ORDER BY s.instructed, s.line_id))::TEXT, 4, '0')
           END AS shipment_code
FROM scenario s
JOIN (SELECT order_key, 'SO-' || to_char(ordered, 'YYYYMM') || '-'
             || lpad((row_number() OVER (PARTITION BY to_char(ordered, 'YYYYMM') ORDER BY ordered, order_key))::TEXT, 4, '0') AS order_code
      FROM (SELECT DISTINCT order_key, ordered FROM scenario) AS d) AS o USING (order_key);

INSERT INTO "受注データ" ("受注番号", "取引先コード", "受注日", "発注方式", "発注日", "作成者", "更新者")
SELECT DISTINCT n.order_code, n.customer, n.ordered, k."発注方式",
       CASE k."発注方式" WHEN '週次発注' THEN n.ordered END, 'sales', 'sales'
FROM numbered n JOIN "顧客マスタ" k ON k."取引先コード" = n.customer
ORDER BY n.order_code;

INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期", "納品先番号",
                              "ステータス", "作成者", "更新者")
SELECT order_code, line_no, customer, product, quantity, due, 1,
       (CASE WHEN stage IN ('計画', '生産') THEN '計画済' ELSE stage END)::"受注明細ステータス", 'sales', 'sales'
FROM numbered ORDER BY line_id;

-- 過ぎた日の工程は、すべて予定どおりに終わったことにする。
INSERT INTO "作業指示データ" ("作業指示番号", "作業指示日", "品目コード", "作業指示数", "場所コード", "ステータス", "作成者", "更新者")
SELECT lot_code, lot_date, product, quantity, 'WH-PRODUCT',
       (CASE WHEN stage = '計画' THEN '計画' WHEN inspected IS NOT NULL THEN '検査済'
             WHEN finish < pg_temp.day(0) THEN '仕上完了' WHEN press < pg_temp.day(0) THEN '仕掛'
             ELSE '指示済' END)::"作業指示ステータス", 'planner', 'planner'
FROM numbered WHERE lot_code IS NOT NULL ORDER BY lot_code;

INSERT INTO "作業指示受注対応データ" ("作業指示番号", "受注明細ID", "対応数量", "作成者", "更新者")
SELECT n.lot_code, m."ID", n.quantity, 'planner', 'planner'
FROM numbered n JOIN "受注明細データ" m ON m."受注番号" = n.order_code AND m."受注行番号" = n.line_no
WHERE n.lot_code IS NOT NULL ORDER BY n.lot_code;

INSERT INTO "作業指示明細データ" ("作業指示番号", "工順", "工程コード", "予定日", "設備コード", "段取順", "作成者", "更新者")
SELECT lot_code, step, process, planned, machine,
       CASE WHEN planned IS NOT NULL THEN row_number() OVER (PARTITION BY machine, planned ORDER BY plan_version, line_id) END,
       'planner', 'planner'
FROM (SELECT n.lot_code, n.line_id, n.plan_version, p.step, p.process, p.planned, p.machine
      FROM numbered n CROSS JOIN LATERAL (VALUES
          (1, 'PRESS', n.press, n.press_machine),
          (2, 'ASM', n.assembly, CASE WHEN n.assembly IS NOT NULL THEN 'ASM-01' END),
          (3, 'FINISH', n.finish, CASE WHEN n.finish IS NOT NULL THEN 'FINISH-01' END)) AS p(step, process, planned, machine)
      WHERE n.lot_code IS NOT NULL) AS d
ORDER BY lot_code, step;

-- 計画の版。第 1 版は前の週の金曜に、割り込みを含む第 2 版は月曜の午後に確定した。
CREATE TEMPORARY TABLE plan_line AS
SELECT date_trunc('week', d."予定日")::DATE AS week, n.plan_version AS since, d."ID" AS detail_id
FROM numbered n JOIN "作業指示明細データ" d ON d."作業指示番号" = n.lot_code
WHERE n.plan_version IS NOT NULL;

INSERT INTO "生産計画データ" ("対象週開始日", "版番号", "確定日時", "作成者", "更新者")
SELECT week, since,
       CASE since WHEN 1 THEN LEAST(week - 3, pg_temp.day(-1)) + TIME '16:00' ELSE week + TIME '13:30' END,
       'planner', 'planner'
FROM (SELECT DISTINCT week, since FROM plan_line) AS v ORDER BY week, since;

INSERT INTO "計画版明細データ" ("計画ID", "作業指示明細ID", "作業指示番号", "作業指示数", "予定日", "設備コード", "段取順", "作成者", "更新者")
SELECT p."ID", d."ID", d."作業指示番号", w."作業指示数", d."予定日", d."設備コード", d."段取順", 'planner', 'planner'
FROM "生産計画データ" p
JOIN plan_line l ON l.week = p."対象週開始日" AND l.since <= p."版番号"
JOIN "作業指示明細データ" d ON d."ID" = l.detail_id
JOIN "作業指示データ" w ON w."作業指示番号" = d."作業指示番号"
ORDER BY p."ID", d."作業指示番号", d."工順";

-- 段取は、金型を替えるプレス加工だけにある。
INSERT INTO "工程実績データ" ("実績番号", "作業指示番号", "工順", "実績連番", "実績区分", "加工数", "段取時間",
                              "発生日時", "入力日時", "担当者コード", "確定要求ID", "作成者", "更新者")
SELECT 'PR-' || to_char(done, 'YYYYMM') || '-'
           || lpad((row_number() OVER (PARTITION BY to_char(done, 'YYYYMM') ORDER BY done, lot_code, step))::TEXT, 5, '0'),
       lot_code, step, 1, '完了', quantity, setup, done, done, worker, gen_random_uuid(), 'factory', 'factory'
FROM (SELECT d."作業指示番号" AS lot_code, d."工順" AS step,
             -- 8 の製品仕上は 10 個足りないまま残し、進捗ボードに遅れとして出す。
             n.quantity - CASE WHEN n.line_id = 8 AND d."工順" = 3 THEN 10 ELSE 0 END AS quantity,
             d."予定日" + TIME '09:30' + d."工順" * INTERVAL '2 hours' AS done,
             CASE d."工程コード" WHEN 'PRESS' THEN 50 + n.line_id % 4 * 10 END AS setup,
             CASE WHEN d."工程コード" <> 'PRESS' THEN 'WK-002' WHEN d."設備コード" = 'PRESS-01' THEN 'WK-001' ELSE 'WK-003' END AS worker
      FROM numbered n JOIN "作業指示明細データ" d ON d."作業指示番号" = n.lot_code
      WHERE n.plan_version IS NOT NULL AND d."予定日" < pg_temp.day(0)) AS r;

INSERT INTO "工程検査データ" ("工程検査番号", "作業指示番号", "検査回", "工程コード", "品目コード", "検査日", "検査担当者コード",
                              "検査数量", "合格数", "不合格数", "判定", "確定要求ID", "作成者", "更新者")
SELECT inspection_code, lot_code, 1, 'FINISH', product, inspected, 'WK-004', quantity, quantity, 0, '合格',
       gen_random_uuid(), 'inspector', 'inspector'
FROM numbered WHERE inspected IS NOT NULL ORDER BY inspection_code;

INSERT INTO "在庫情報" ("場所コード", "品目コード", "作業指示番号", "在庫開始日", "作成者", "更新者")
SELECT 'WH-PRODUCT', product, lot_code, inspected, 'inspector', 'inspector'
FROM numbered WHERE inspected IS NOT NULL ORDER BY inspection_code;

INSERT INTO "受注引当データ" ("受注明細ID", "在庫ID", "引当数量", "引当契機", "引当要求ID", "作成者", "更新者")
SELECT m."ID", z."ID", n.quantity, '検査時自動', gen_random_uuid(), 'inspector', 'inspector'
FROM numbered n
JOIN "受注明細データ" m ON m."受注番号" = n.order_code AND m."受注行番号" = n.line_no
JOIN "在庫情報" z ON z."作業指示番号" = n.lot_code
ORDER BY n.inspection_code;

INSERT INTO "出荷データ" ("出荷番号", "取引先コード", "納品先番号", "出荷予定日", "出荷日", "納品日", "ステータス",
                          "指示要求ID", "納品要求ID", "作成者", "更新者")
SELECT shipment_code, customer, 1, COALESCE(shipped, pg_temp.day(0)), shipped, delivered,
       (CASE WHEN delivered IS NULL THEN '出荷指示' ELSE '納品済' END)::"出荷ステータス",
       gen_random_uuid(), CASE WHEN delivered IS NOT NULL THEN gen_random_uuid() END, 'planner', 'planner'
FROM numbered WHERE shipment_code IS NOT NULL ORDER BY shipment_code;

INSERT INTO "出荷明細データ" ("出荷番号", "出荷行番号", "受注明細ID", "受注引当ID", "品目コード", "指示数量", "実績数量", "作成者", "更新者")
SELECT n.shipment_code, 1, h."受注明細ID", h."ID", n.product, n.quantity,
       CASE WHEN n.delivered IS NOT NULL THEN n.quantity END, 'planner', 'planner'
FROM numbered n
JOIN "在庫情報" z ON z."作業指示番号" = n.lot_code
JOIN "受注引当データ" h ON h."在庫ID" = z."ID"
WHERE n.shipment_code IS NOT NULL ORDER BY n.shipment_code;

-- 受払は、検査で入庫、引当、納品で出荷の順に残す。
INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時", "受注引当ID",
                              "工程検査番号", "出荷明細ID", "作成者", "更新者")
SELECT z."ID", u.seq, u.kind::"受払区分", u.stock * n.quantity, u.allocated * n.quantity, u.at,
       CASE WHEN u.seq > 1 THEN h."ID" END, CASE u.seq WHEN 1 THEN n.inspection_code END,
       CASE u.seq WHEN 3 THEN s."ID" END, u.actor, u.actor
FROM numbered n
JOIN "在庫情報" z ON z."作業指示番号" = n.lot_code
JOIN "受注引当データ" h ON h."在庫ID" = z."ID"
LEFT JOIN "出荷明細データ" s ON s."受注引当ID" = h."ID"
CROSS JOIN LATERAL (VALUES
    (1, '検査入庫', 1, 0, n.inspected + TIME '16:30', 'inspector'),
    (2, '引当', 0, 1, n.inspected + TIME '16:30', 'inspector'),
    (3, '出荷', -1, -1, n.delivered + TIME '17:00', 'planner')) AS u(seq, kind, stock, allocated, at, actor)
WHERE u.at IS NOT NULL
ORDER BY u.at, z."ID", u.seq;

-- 画面から登録したときに、続きの番号が付くようにする。
INSERT INTO "採番履歴データ" ("採番コード", "採番年月", "最終番号", "作成者", "更新者")
SELECT kind, period, max(number), 'system', 'system'
FROM (
    SELECT 'ITEM' AS kind, '-' AS period, split_part("品目コード", '-', 2)::BIGINT AS number FROM "品目マスタ"
    UNION ALL SELECT 'ORDER', split_part("受注番号", '-', 2), split_part("受注番号", '-', 3)::BIGINT FROM "受注データ"
    UNION ALL SELECT 'WORK_ORDER', split_part("作業指示番号", '-', 2), split_part("作業指示番号", '-', 3)::BIGINT FROM "作業指示データ"
    UNION ALL SELECT 'PROCESS_RESULT', split_part("実績番号", '-', 2), split_part("実績番号", '-', 3)::BIGINT FROM "工程実績データ"
    UNION ALL SELECT 'INSPECTION', split_part("工程検査番号", '-', 2), split_part("工程検査番号", '-', 3)::BIGINT FROM "工程検査データ"
    UNION ALL SELECT 'SHIPMENT', split_part("出荷番号", '-', 2), split_part("出荷番号", '-', 3)::BIGINT FROM "出荷データ"
) AS used
GROUP BY kind, period;

DROP TABLE plan_line, numbered, scenario;
