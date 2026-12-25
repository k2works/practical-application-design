-- 製品の単位と、製品コードの採番。

INSERT INTO "単位マスタ" ("単位コード", "単位記号", "単位名", "作成者", "更新者") VALUES
    ('PCS', '個', '個', 'system', 'system');

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('ITEM', '品目コード（製品）', 'PROD', 'SEQUENTIAL', 4, 'system', 'system');
