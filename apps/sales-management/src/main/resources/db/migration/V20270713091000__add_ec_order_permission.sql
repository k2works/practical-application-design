-- 操作「EC 注文」（US-36。IT27 Bolt 106-5）。EC 注文の一覧と、EC 商品の対応表を扱うのは、EC 担当と経営（専務）と管理者。
INSERT INTO "役割操作権限" ("役割", "操作", "作成者", "更新者") VALUES
    ('EC 担当', 'EC注文', 'system', 'system'),
    ('経営', 'EC注文', 'system', 'system'),
    ('管理者', 'EC注文', 'system', 'system');
