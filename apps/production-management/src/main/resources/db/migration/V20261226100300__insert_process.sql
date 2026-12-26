-- 場所、工程、ロット番号の採番。

INSERT INTO "場所マスタ" ("場所コード", "場所名", "場所区分", "作成者", "更新者") VALUES
    ('WH-PRODUCT', '製品倉庫', '倉庫', 'system', 'system'),
    ('MF-PRESS', 'プレス加工場', '製造', 'system', 'system'),
    ('MF-FINISH', '製品仕上場', '製造', 'system', 'system'),
    ('MF-SHEET', '板金加工場', '製造', 'system', 'system'),
    ('INSPECTION', '検査場', '検査', 'system', 'system'),
    ('SHIPPING', '出荷場', '出荷', 'system', 'system');

INSERT INTO "工程マスタ" ("工程コード", "工程名", "工程区分", "場所コード", "作成者", "更新者") VALUES
    ('PRESS', 'プレス加工', '社内', 'MF-PRESS', 'system', 'system'),
    ('ASM', '製品部品組付', '社内', 'MF-FINISH', 'system', 'system'),
    ('FINISH', '製品仕上', '社内', 'MF-FINISH', 'system', 'system'),
    ('SHEET', '板金加工', '社内', 'MF-SHEET', 'system', 'system');

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('WORK_ORDER', '作業指示番号（ロット番号）', 'LT', 'DAILY', 3, 'system', 'system');
