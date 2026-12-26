-- 手元とデモ環境だけに入れる、架空の金型と、製品ごとの標準工程の設定。
INSERT INTO "金型マスタ" ("金型コード", "金型名", "作成者", "更新者") VALUES
    ('D-001', '（架空）両手鍋 24cm 用', 'system', 'system'),
    ('D-002', '（架空）寸胴鍋 30cm 用', 'system', 'system'),
    ('D-003', '（架空）角トレー 大 用', 'system', 'system'),
    ('D-004', '（架空）ティーポット 1.2L 用', 'system', 'system'),
    ('D-005', '（架空）片手鍋 18cm 用', 'system', 'system'),
    ('D-006', '（架空）アウトドア食器 用', 'system', 'system'),
    ('D-007', '（架空）アウトドア鍋 20cm 用', 'system', 'system');

UPDATE "工程表" SET "基準加工数" = CASE "工程コード" WHEN 'PRESS' THEN 600 WHEN 'ASM' THEN 300 ELSE 400 END,
    "段取時間" = CASE WHEN "工程コード" = 'PRESS' THEN 45 END,
    "金型コード" = CASE WHEN "工程コード" = 'PRESS' THEN 'D-' || right("品目コード", 3) END,
    "更新者" = 'system'
WHERE "品目コード" BETWEEN 'PROD-0001' AND 'PROD-0007';

INSERT INTO "工程表設備" ("品目コード", "工順", "設備コード", "作成者", "更新者")
SELECT p."品目コード", p."工順", m."設備コード", 'system', 'system'
FROM "工程表" p JOIN "設備マスタ" m ON m."工程コード" = p."工程コード"
WHERE p."品目コード" BETWEEN 'PROD-0001' AND 'PROD-0007';
