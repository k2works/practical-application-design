-- 手元とデモ環境だけに入れる、資材、需要計画、金型製作、不良、技能の架空のデータ。日付は、起動した日を基準に決める。
CREATE FUNCTION pg_temp.jst(n INTEGER) RETURNS DATE LANGUAGE sql AS $$
    SELECT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo')::DATE + n
$$;

-- 設計課と金型製作課の利用者。パスワードは起動のときに決める。
INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "作成者", "更新者") VALUES
    ('design', '（架空）設計課', '200', '!', 'system', 'system'),
    ('diemaking', '（架空）金型製作課', '200', '!', 'system', 'system');
INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
    SELECT u."利用者ID", r.role::"役割", 'system', 'system'
    FROM "利用者マスタ" u
    JOIN (VALUES ('design', '設計課'), ('diemaking', '金型製作課'), ('admin', '設計課'), ('admin', '金型製作課'))
        AS r(login, role) ON r.login = u."ログインID";

INSERT INTO "担当者マスタ" ("担当者コード", "担当者名", "部門コード", "作成者", "更新者") VALUES
    ('WK-005', '（架空）金型担当 E', '200', 'system', 'system'),
    ('WK-006', '（架空）金型担当 F', '200', 'system', 'system');

-- 資材と資材構成。
INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "単位コード", "作成者", "更新者") VALUES
    ('MAT-0001', 'アルミ円板 1.5mm', '材料', 'SHT', 'system', 'system'),
    ('MAT-0002', 'ステンレス板 0.8mm', '材料', 'SHT', 'system', 'system'),
    ('MAT-0003', '樹脂の取っ手', '部品', 'PCS', 'system', 'system');
INSERT INTO "資材マスタ" ("品目コード", "調達日数", "仕入先名", "作成者", "更新者") VALUES
    ('MAT-0001', 10, '（架空）板材商事', 'system', 'system'),
    ('MAT-0002', 14, '（架空）板材商事', 'system', 'system'),
    ('MAT-0003', 7, '（架空）成形工業', 'system', 'system');
INSERT INTO "部品構成表" ("品目コード", "工程コード", "資材品目コード", "使用量", "作成者", "更新者") VALUES
    ('PROD-0001', 'PRESS', 'MAT-0001', 1, 'system', 'system'),
    ('PROD-0001', 'ASM', 'MAT-0003', 2, 'system', 'system'),
    ('PROD-0002', 'PRESS', 'MAT-0002', 1, 'system', 'system'),
    ('PROD-0003', 'PRESS', 'MAT-0002', 1, 'system', 'system'),
    ('PROD-0004', 'ASM', 'MAT-0003', 1, 'system', 'system'),
    ('PROD-0005', 'PRESS', 'MAT-0001', 1, 'system', 'system'),
    ('PROD-0005', 'ASM', 'MAT-0003', 1, 'system', 'system');

INSERT INTO "資材発注データ" ("発注番号", "資材品目コード", "仕入先名", "発注数量", "発注日", "納期", "ステータス",
                              "確定要求ID", "作成者", "更新者")
SELECT 'PO-' || to_char(pg_temp.jst(ordered), 'YYYYMM') || '-' || number, material, supplier, quantity,
       pg_temp.jst(ordered), pg_temp.jst(due), status::"資材発注ステータス", gen_random_uuid(), 'material', 'material'
FROM (VALUES
    ('9001', 'MAT-0001', '（架空）板材商事', 500, -40, -30, '入荷完了'),
    ('0001', 'MAT-0002', '（架空）板材商事', 400, -3, 11, '発注済')) AS p(number, material, supplier, quantity, ordered, due, status);

INSERT INTO "資材調整データ" ("品目コード", "調整日時", "帳簿数量", "実棚数量", "理由", "確定要求ID", "作成者", "更新者")
SELECT material, pg_temp.jst(-45) + TIME '17:00', 0, quantity, '導入時の数え', gen_random_uuid(), 'material', 'material'
FROM (VALUES ('MAT-0001', 300), ('MAT-0002', 350), ('MAT-0003', 200)) AS s(material, quantity);

INSERT INTO "在庫情報" ("場所コード", "品目コード", "在庫開始日", "作成者", "更新者")
SELECT 'WH-MATERIAL', "品目コード", pg_temp.jst(-45), 'material', 'material' FROM "資材マスタ" ORDER BY "品目コード";

INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時", "資材調整ID", "作成者", "更新者")
SELECT z."ID", 1, '資材調整', a."実棚数量", 0, a."調整日時", a."ID", 'material', 'material'
FROM "資材調整データ" a JOIN "在庫情報" z ON z."場所コード" = 'WH-MATERIAL' AND z."品目コード" = a."品目コード";
INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時", "資材発注ID", "作成者", "更新者")
SELECT z."ID", 2, '入荷', o."発注数量", 0, o."納期" + TIME '10:00', o."ID", 'material', 'material'
FROM "資材発注データ" o JOIN "在庫情報" z ON z."場所コード" = 'WH-MATERIAL' AND z."品目コード" = o."資材品目コード"
WHERE o."ステータス" = '入荷完了';

-- X 社の販売予測（3 か月分）と、今の次の月の需要計画。
INSERT INTO "販売予測データ" ("取引先コード", "ファイル名", "確定要求ID", "作成者", "更新者") VALUES
    ('CUS-003', 'forecast-x.csv', gen_random_uuid(), 'planner', 'planner');
INSERT INTO "販売予測明細データ" ("販売予測ID", "品目コード", "対象月", "数量", "作成者", "更新者")
SELECT d."ID", f.product, (date_trunc('month', pg_temp.jst(0)) + f.months * INTERVAL '1 month')::DATE, f.quantity,
       'planner', 'planner'
FROM "販売予測データ" d CROSS JOIN (VALUES
    ('PROD-0006', 1, 800), ('PROD-0006', 2, 1200), ('PROD-0006', 3, 3600),
    ('PROD-0007', 1, 500), ('PROD-0007', 2, 700), ('PROD-0007', 3, 900)) AS f(product, months, quantity);
INSERT INTO "需要計画データ" ("品目コード", "対象月", "数量", "根拠予測数", "作成者", "更新者")
SELECT "品目コード", "対象月", "数量", "数量", 'planner', 'planner'
FROM "販売予測明細データ" WHERE "対象月" = (date_trunc('month', pg_temp.jst(0)) + INTERVAL '1 month')::DATE;

-- 金型製作の案件。1 件は製作中、1 件は受け付けたところ。
INSERT INTO "金型製作案件データ" ("案件番号", "取引先コード", "製品名", "デザイン図", "受領日", "希望納期", "状態", "作成者", "更新者")
SELECT 'DC-' || to_char(pg_temp.jst(received), 'YYYYMM') || '-' || number, customer, name, drawing,
       pg_temp.jst(received), pg_temp.jst(due), status, 'design', 'design'
FROM (VALUES
    ('9001', 'CUS-003', 'アウトドア用ケトル 0.8L', 'DRW-X-021', -40, 30, '製作中'),
    ('0001', 'CUS-001', '業務用 ミルクパン 15cm', 'DRW-A-007', -2, 75, '受付')) AS c(number, customer, name, drawing, received, due, status);
INSERT INTO "案件工程データ" ("案件番号", "工程", "予定日", "担当者コード", "実績日", "作成者", "更新者")
SELECT c."案件番号", p.step, pg_temp.jst(p.planned), p.worker, pg_temp.jst(p.actual), 'diemaking', 'diemaking'
FROM "金型製作案件データ" c CROSS JOIN (VALUES
    ('設計', -28, 'WK-005', -27), ('部品加工', -12, 'WK-006', -10), ('組立', 3, 'WK-005', NULL::INTEGER),
    ('仕上', 10, 'WK-006', NULL), ('試作', 17, 'WK-005', NULL)) AS p(step, planned, worker, actual)
WHERE c."状態" = '製作中';
INSERT INTO "案件記録データ" ("案件番号", "区分", "日付", "内容", "作成者", "更新者")
SELECT "案件番号", '仕様確定', pg_temp.jst(-35), '注ぎ口の形と板厚 0.8mm を確認しました。', 'design', 'design'
FROM "金型製作案件データ" WHERE "状態" = '製作中';

-- 過ぎた月に、検査で全数が不合格になったロットが 2 つ。片方は不良を記録済み、片方は記録を待つ。
CREATE TEMPORARY TABLE failed_lot (number TEXT, product TEXT, quantity INTEGER, days INTEGER);
INSERT INTO failed_lot VALUES ('901', 'PROD-0001', 12, -65), ('902', 'PROD-0004', 8, -34);
INSERT INTO "作業指示データ" ("作業指示番号", "作業指示日", "品目コード", "作業指示数", "場所コード", "ステータス", "作成者", "更新者")
SELECT 'LT-' || to_char(pg_temp.jst(days - 7), 'YYYYMMDD') || '-' || number, pg_temp.jst(days - 7), product, quantity,
       'WH-PRODUCT', '検査済', 'planner', 'planner'
FROM failed_lot;
INSERT INTO "作業指示明細データ" ("作業指示番号", "工順", "工程コード", "予定日", "作成者", "更新者")
SELECT 'LT-' || to_char(pg_temp.jst(f.days - 7), 'YYYYMMDD') || '-' || f.number, p.step, p.process,
       pg_temp.jst(f.days - 4 + p.step), 'planner', 'planner'
FROM failed_lot f CROSS JOIN (VALUES (1, 'PRESS'), (2, 'ASM'), (3, 'FINISH')) AS p(step, process);
INSERT INTO "工程検査データ" ("工程検査番号", "作業指示番号", "検査回", "工程コード", "品目コード", "検査日", "検査担当者コード",
                              "検査数量", "合格数", "不合格数", "判定", "確定要求ID", "作成者", "更新者")
SELECT 'IN-' || to_char(pg_temp.jst(days), 'YYYYMM') || '-9' || number,
       'LT-' || to_char(pg_temp.jst(days - 7), 'YYYYMMDD') || '-' || number, 1, 'FINISH', product, pg_temp.jst(days),
       'WK-004', quantity, 0, quantity, '不合格', gen_random_uuid(), 'inspector', 'inspector'
FROM failed_lot;
INSERT INTO "不良データ" ("工程検査番号", "工程コード", "原因区分", "内容", "数量", "確定要求ID", "作成者", "更新者")
SELECT 'IN-' || to_char(pg_temp.jst(f.days), 'YYYYMM') || '-9' || f.number, d.process, d.cause, d.note, d.quantity,
       gen_random_uuid(), 'inspector', 'inspector'
FROM failed_lot f CROSS JOIN (VALUES
    ('PRESS', '段取と金型', '縁にしわが出た', 9), ('FINISH', '仕上', '研磨の傷', 3)) AS d(process, cause, note, quantity)
WHERE f.number = '901';

-- 技能マップ、作業標準、OJT。
INSERT INTO "技能マスタ" ("技能名", "作成者", "更新者") VALUES
    ('プレスの段取', 'diemaking', 'diemaking'),
    ('金型の仕上', 'diemaking', 'diemaking'),
    ('金型の組立', 'diemaking', 'diemaking');
INSERT INTO "技能マップデータ" ("技能ID", "担当者コード", "レベル", "作成者", "更新者")
SELECT s."技能ID", m.worker, m.level, 'diemaking', 'diemaking'
FROM "技能マスタ" s JOIN (VALUES
    ('プレスの段取', 'WK-001', '指導可'), ('プレスの段取', 'WK-003', '指導付き'),
    ('金型の仕上', 'WK-006', '指導可'), ('金型の仕上', 'WK-005', '指導付き'),
    ('金型の組立', 'WK-005', '単独'), ('金型の組立', 'WK-006', '単独')) AS m(skill, worker, level) ON m.skill = s."技能名";
INSERT INTO "作業標準データ" ("技能ID", "版", "本文", "作成者", "更新者")
SELECT "技能ID", 1, E'1. 金型の番号と作業指示を照らし合わせる。\n2. 下死点の高さを記録の値に合わせる。\n3. 1 個目を打ち、縁のしわと傷を確かめる。', 'diemaking', 'diemaking'
FROM "技能マスタ" WHERE "技能名" = 'プレスの段取';
INSERT INTO "OJT計画データ" ("担当者コード", "指導者コード", "技能ID", "目標レベル", "開始日", "終了日", "確定要求ID", "作成者", "更新者")
SELECT 'WK-005', 'WK-006', "技能ID", '単独', pg_temp.jst(-30), pg_temp.jst(60), gen_random_uuid(), 'diemaking', 'diemaking'
FROM "技能マスタ" WHERE "技能名" = '金型の仕上';
INSERT INTO "OJT実績データ" ("OJT番号", "実施日", "内容", "確定要求ID", "作成者", "更新者")
SELECT "OJT番号", pg_temp.jst(-14), '磨きの順番と面の確かめ方を、指導者と一緒に行いました。', gen_random_uuid(), 'diemaking', 'diemaking'
FROM "OJT計画データ";

INSERT INTO "採番履歴データ" ("採番コード", "採番年月", "最終番号", "作成者", "更新者")
SELECT 'MATERIAL', '-', 3, 'system', 'system'
UNION ALL SELECT 'PURCHASE', split_part("発注番号", '-', 2), max(split_part("発注番号", '-', 3)::BIGINT), 'system', 'system'
    FROM "資材発注データ" GROUP BY 2
UNION ALL SELECT 'DIE_CASE', split_part("案件番号", '-', 2), max(split_part("案件番号", '-', 3)::BIGINT), 'system', 'system'
    FROM "金型製作案件データ" GROUP BY 2;

DROP TABLE failed_lot;
