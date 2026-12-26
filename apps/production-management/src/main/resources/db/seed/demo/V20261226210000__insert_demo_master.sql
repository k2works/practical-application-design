-- 手元とデモ環境だけに入れる、架空のマスタ。製品と販売先の構成は、事例（docs/strategy/business_case.md）に合わせる。
UPDATE "納品先マスタ" SET "納品リードタイム日数" = 1, "更新者" = 'system' WHERE "取引先コード" = 'CUS-001';

INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分", "作成者", "更新者") VALUES
    ('CUS-002', '（架空）卸売 B 社', '得意先', 'system', 'system'),
    ('CUS-003', '（架空）ホームセンター X 社', '得意先', 'system', 'system');
INSERT INTO "納品先マスタ" ("取引先コード", "納品先番号", "納品先名", "納品リードタイム日数", "作成者", "更新者") VALUES
    ('CUS-002', 1, '（架空）B 社 西日本倉庫', 2, 'system', 'system'),
    ('CUS-003', 1, '（架空）X 社 物流センター', 1, 'system', 'system');
INSERT INTO "顧客マスタ" ("取引先コード", "顧客区分", "発注方式", "納期条件区分", "納期日数", "既定納品先番号", "作成者", "更新者") VALUES
    ('CUS-002', '卸売企業', '月次依頼', '納品指定日', NULL, 1, 'system', 'system'),
    ('CUS-003', 'X社PB', '週次発注', '発注日起算', 7, 1, 'system', 'system');

INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "製品区分", "材質", "価格帯", "単位コード", "作成者", "更新者") VALUES
    ('PROD-0001', '業務用 両手鍋 24cm', '製品', 'プレス加工製品', 'アルミニウム', NULL, 'PCS', 'system', 'system'),
    ('PROD-0002', '業務用 寸胴鍋 30cm', '製品', 'プレス加工製品', 'ステンレス', NULL, 'PCS', 'system', 'system'),
    ('PROD-0003', '業務用 角トレー 大', '製品', 'プレス加工製品', 'ステンレス', NULL, 'PCS', 'system', 'system'),
    ('PROD-0004', '業務用 ティーポット 1.2L', '製品', 'プレス加工製品', 'ステンレス', NULL, 'PCS', 'system', 'system'),
    ('PROD-0005', '業務用 片手鍋 18cm', '製品', 'プレス加工製品', 'アルミニウム', NULL, 'PCS', 'system', 'system'),
    ('PROD-0006', 'アウトドア食器セット 4 人用', '製品', 'プレス加工製品', 'アルミニウム', '中価格帯', 'PCS', 'system', 'system'),
    ('PROD-0007', 'アウトドア鍋 20cm', '製品', 'プレス加工製品', 'アルミニウム', '中価格帯', 'PCS', 'system', 'system'),
    ('PROD-0008', '調理台 幅 1200mm', '製品', '板金加工製品', 'ステンレス', NULL, 'PCS', 'system', 'system'),
    ('PROD-0009', '収納ラック 4 段', '製品', '板金加工製品', 'ステンレス', NULL, 'PCS', 'system', 'system'),
    ('PROD-0010', 'ワゴン 3 段', '製品', '板金加工製品', 'ステンレス', NULL, 'PCS', 'system', 'system');
-- 板金加工製品の工程は製品ごとに違うので、画面から登録したときと同じく、まだ決めない。
INSERT INTO "工程表" ("品目コード", "工順", "工程コード", "作成者", "更新者")
SELECT "品目コード", p.step, p.process, 'system', 'system'
FROM "品目マスタ" CROSS JOIN (VALUES (1, 'PRESS'), (2, 'ASM'), (3, 'FINISH')) AS p(step, process)
WHERE "製品区分" = 'プレス加工製品' ORDER BY "品目コード", p.step;

UPDATE "担当者マスタ" SET "担当者名" = '（架空）プレス担当 A', "更新者" = 'system' WHERE "担当者コード" = 'WK-001';
UPDATE "担当者マスタ" SET "担当者名" = '（架空）仕上担当 B', "更新者" = 'system' WHERE "担当者コード" = 'WK-002';
INSERT INTO "担当者マスタ" ("担当者コード", "担当者名", "部門コード", "作成者", "更新者") VALUES
    ('WK-003', '（架空）プレス担当 C', '200', 'system', 'system'),
    ('WK-004', '（架空）検査担当 D', '400', 'system', 'system');

-- 役割ごとの画面の違いを見るための利用者。パスワードは起動のときに決める。
INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "作成者", "更新者") VALUES
    ('sales', '（架空）営業', '100', '!', 'system', 'system'),
    ('planner', '（架空）生産管理', '100', '!', 'system', 'system'),
    ('factory', '（架空）製造', '200', '!', 'system', 'system'),
    ('inspector', '（架空）品質管理', '400', '!', 'system', 'system'),
    ('president', '（架空）社長', '100', '!', 'system', 'system');
INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
SELECT u."利用者ID", r.role::"役割", 'system', 'system'
FROM "利用者マスタ" u
JOIN (VALUES ('sales', '営業'), ('planner', '生産管理課'), ('factory', '製造課'),
             ('inspector', '品質管理課'), ('president', '社長')) AS r(login, role) ON r.login = u."ログインID";
