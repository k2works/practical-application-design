-- 導入時の在庫は、移行用ロット（MG-）の検査済の在庫として受け入れる（運用設計 9.1）。
ALTER TABLE "在庫受払データ" DROP CONSTRAINT "CK_在庫受払_増減";
ALTER TABLE "在庫受払データ" ADD CONSTRAINT "CK_在庫受払_増減" CHECK (CASE "受払区分"
        WHEN '検査入庫' THEN "在庫増減数" > 0 AND "引当増減数" = 0
        WHEN '引当' THEN "在庫増減数" = 0 AND "引当増減数" > 0
        WHEN '引当解除' THEN "在庫増減数" = 0 AND "引当増減数" < 0
        WHEN '出荷' THEN "在庫増減数" < 0 AND "引当増減数" = "在庫増減数"
        WHEN '棚卸調整' THEN "在庫増減数" <> 0 AND "引当増減数" = 0
        WHEN '移行' THEN "在庫増減数" > 0 AND "引当増減数" = 0
        END);

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('MIGRATION_LOT', '移行用ロット番号', 'MG', 'MONTHLY', 4, 'system', 'system');
