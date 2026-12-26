-- 手元とデモ環境だけに入れる、架空の X 社の製品コード。
INSERT INTO "顧客別製品コード" ("取引先コード", "顧客側製品コード", "品目コード", "作成者", "更新者") VALUES
    ('CUS-003', 'HC-OD-101', 'PROD-0006', 'system', 'system'),
    ('CUS-003', 'HC-OD-102', 'PROD-0007', 'system', 'system');

-- 画面から登録する顧客のコードを、架空の顧客の次から始める。
INSERT INTO "採番履歴データ" ("採番コード", "採番年月", "最終番号", "作成者", "更新者")
SELECT 'CUSTOMER', '-', max(split_part("取引先コード", '-', 2)::BIGINT), 'system', 'system'
FROM "取引先マスタ" WHERE "取引先コード" ~ '^CUS-[0-9]+$'
HAVING count(*) > 0;
