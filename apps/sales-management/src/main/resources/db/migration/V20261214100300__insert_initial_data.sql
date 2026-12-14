-- 初期データ。パスワードは入れない（! は未設定で、誰もログインできない）。

INSERT INTO "部門マスタ" ("部門コード", "開始日", "部門名", "組織階層", "部門パス", "最下層区分", "作成者", "更新者") VALUES
    ('000000', DATE '2027-01-01', '本社', 1, '000000', FALSE, 'system', 'system'),
    ('100000', DATE '2027-01-01', '食肉製造・販売事業', 2, '000000~100000', FALSE, 'system', 'system'),
    ('110000', DATE '2027-01-01', '食肉加工部門', 3, '000000~100000~110000', FALSE, 'system', 'system'),
    ('111000', DATE '2027-01-01', '牛肉・豚肉・鶏肉課', 4, '000000~100000~110000~111000', TRUE, 'system', 'system'),
    ('112000', DATE '2027-01-01', '食肉加工品課', 4, '000000~100000~110000~112000', TRUE, 'system', 'system'),
    ('120000', DATE '2027-01-01', '小売販売部門', 3, '000000~100000~120000', FALSE, 'system', 'system'),
    ('121000', DATE '2027-01-01', '直営小売店課', 4, '000000~100000~120000~121000', TRUE, 'system', 'system'),
    ('122000', DATE '2027-01-01', '百貨店・スーパー向け販売課', 4, '000000~100000~120000~122000', TRUE, 'system', 'system'),
    ('130000', DATE '2027-01-01', '新規取引先開拓部門', 3, '000000~100000~130000', FALSE, 'system', 'system'),
    ('131000', DATE '2027-01-01', 'ホテル・旅館向け課', 4, '000000~100000~130000~131000', TRUE, 'system', 'system'),
    ('132000', DATE '2027-01-01', '飲食店向け課', 4, '000000~100000~130000~132000', TRUE, 'system', 'system'),
    ('200000', DATE '2027-01-01', '食肉加工品事業', 2, '000000~200000', FALSE, 'system', 'system'),
    ('210000', DATE '2027-01-01', '自社ブランド部門', 3, '000000~200000~210000', FALSE, 'system', 'system'),
    ('211000', DATE '2027-01-01', '贈答用製品製造課', 4, '000000~200000~210000~211000', TRUE, 'system', 'system'),
    ('212000', DATE '2027-01-01', '道の駅・土産物製品販売課', 4, '000000~200000~210000~212000', TRUE, 'system', 'system'),
    ('220000', DATE '2027-01-01', '相手先ブランド製造（OEM）部門', 3, '000000~200000~220000', FALSE, 'system', 'system'),
    ('221000', DATE '2027-01-01', '客先要望対応課', 4, '000000~200000~220000~221000', TRUE, 'system', 'system'),
    ('300000', DATE '2027-01-01', 'コンサルティング事業', 2, '000000~300000', FALSE, 'system', 'system'),
    ('310000', DATE '2027-01-01', '顧客対応部門', 3, '000000~300000~310000', FALSE, 'system', 'system'),
    ('311000', DATE '2027-01-01', 'メニュー提案課', 4, '000000~300000~310000~311000', TRUE, 'system', 'system'),
    ('312000', DATE '2027-01-01', '半加工商品提供課', 4, '000000~300000~310000~312000', TRUE, 'system', 'system');

INSERT INTO "社員マスタ" ("社員コード", "社員名", "部門コード", "開始日", "作成者", "更新者") VALUES
    ('EMP-001', '専務', '000000', DATE '2027-01-01', 'system', 'system'),
    ('EMP-002', '店舗スタッフ', '121000', DATE '2027-01-01', 'system', 'system');

INSERT INTO "利用者マスタ" ("ログインID", "社員コード", "パスワードハッシュ", "利用者状態", "初回設定済", "作成者", "更新者") VALUES
    ('senmu', 'EMP-001', '!', '有効', TRUE, 'system', 'system'),
    ('staff', 'EMP-002', '!', '有効', TRUE, 'system', 'system');

INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
    SELECT "利用者ID", '経営', 'system', 'system' FROM "利用者マスタ" WHERE "ログインID" = 'senmu';

INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
    SELECT "利用者ID", '管理者', 'system', 'system' FROM "利用者マスタ" WHERE "ログインID" = 'senmu';

INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
    SELECT "利用者ID", '店舗スタッフ', 'system', 'system' FROM "利用者マスタ" WHERE "ログインID" = 'staff';

INSERT INTO "商品分類マスタ" ("商品分類コード", "商品分類名", "商品分類階層", "商品分類パス", "最下層区分", "作成者", "更新者") VALUES
    ('MEAT', '食肉', 0, 'MEAT', FALSE, 'system', 'system'),
    ('BEEF', '牛肉', 1, 'MEAT~BEEF', TRUE, 'system', 'system'),
    ('PORK', '豚肉', 1, 'MEAT~PORK', TRUE, 'system', 'system'),
    ('CHKN', '鶏肉', 1, 'MEAT~CHKN', TRUE, 'system', 'system'),
    ('PROC', '加工品', 0, 'PROC', TRUE, 'system', 'system'),
    ('DELI', '総菜', 0, 'DELI', TRUE, 'system', 'system'),
    ('PREP', '半調理品', 0, 'PREP', TRUE, 'system', 'system'),
    ('GIFT', 'ギフトセット', 0, 'GIFT', TRUE, 'system', 'system');

INSERT INTO "消費税率マスタ" ("税率区分", "適用開始日", "税率", "作成者", "更新者") VALUES
    ('標準税率', DATE '2019-10-01', 0.100, 'system', 'system'),
    ('軽減税率', DATE '2019-10-01', 0.080, 'system', 'system'),
    ('非課税', DATE '2019-10-01', 0.000, 'system', 'system');

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('SALES', '売上番号', 'SL', 'MONTHLY', 5, 'system', 'system'),
    ('RETAIL_SALE', '店頭販売番号', 'TS', 'DAILY', 4, 'system', 'system'),
    ('PROPOSAL', '提案番号', 'PR', 'MONTHLY', 4, 'system', 'system'),
    ('NOTICE', '案内番号', 'NT', 'MONTHLY', 4, 'system', 'system'),
    ('REDBLACK', '赤黒処理番号', 'RB', 'MONTHLY', 4, 'system', 'system'),
    ('CONSUMER', '最終消費者の取引先コード', 'CST', 'SEQUENTIAL', 6, 'system', 'system'),
    ('PRODUCT', '商品コード', 'PD', 'SEQUENTIAL', 6, 'system', 'system');
