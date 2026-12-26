-- 手元とデモ環境だけに入れる、架空の設備。本物は、Bolt 3 の登録の画面から入れる。
INSERT INTO "設備マスタ" ("設備コード", "設備名", "工程コード", "段取あり", "作成者", "更新者") VALUES
    ('PRESS-01', '（架空）プレス加工機 1 号機', 'PRESS', TRUE, 'system', 'system'),
    ('PRESS-02', '（架空）プレス加工機 2 号機', 'PRESS', TRUE, 'system', 'system'),
    ('ASM-01', '（架空）組付台 1', 'ASM', FALSE, 'system', 'system'),
    ('FINISH-01', '（架空）仕上台 1', 'FINISH', FALSE, 'system', 'system');
