-- 手元の稽古（npx gulp infra:rehearse）で、空でない DB の整合を確かめるための見本。本番には使わない。
-- 期首残高の仕訳 1 件と通常の仕訳 1 件を確定し、月次の残高と採番を合わせる。
BEGIN;

INSERT INTO "会計年度マスタ" ("決算期", "開始日", "終了日", "会計年度状態", "作成者", "更新者")
VALUES (2099, DATE '2099-04-01', DATE '2100-03-31', '稼働中', 'rehearsal', 'rehearsal');
INSERT INTO "会計期間マスタ" ("決算期", "月度", "開始日", "終了日", "会計期間状態", "作成者", "更新者")
VALUES (2099, 1, DATE '2099-04-01', DATE '2099-04-30', '記帳可', 'rehearsal', 'rehearsal');

INSERT INTO "仕訳" ("ID", "起票日", "入力日", "決算期", "月度", "仕訳区分", "仕訳状態", "摘要",
    "決算仕訳フラグ", "入力者ID", "作成者", "更新者")
SELECT v.id, v.day, v.day, 2099, 1, v.kind::"仕訳区分", '下書き', '稽古の見本', 0,
    (SELECT MIN("利用者ID") FROM "利用者マスタ"), 'rehearsal', 'rehearsal'
FROM (VALUES (-2, DATE '2099-04-01', '期首残高'), (-1, DATE '2099-04-10', '通常')) AS v(id, day, kind);
INSERT INTO "仕訳明細" ("仕訳ID", "仕訳行番号", "作成者", "更新者")
VALUES (-2, 1, 'rehearsal', 'rehearsal'), (-2, 2, 'rehearsal', 'rehearsal'),
       (-1, 1, 'rehearsal', 'rehearsal'), (-1, 2, 'rehearsal', 'rehearsal');
INSERT INTO "仕訳貸借明細" ("仕訳ID", "仕訳行番号", "仕訳行貸借区分", "勘定科目コード", "仕訳金額",
    "課税取引コード", "消費税率", "作成者", "更新者")
VALUES (-2, 1, '借方', '10000', 1000, '99', 0, 'rehearsal', 'rehearsal'),
       (-2, 2, '貸方', '30000', 1000, '99', 0, 'rehearsal', 'rehearsal'),
       (-1, 1, '借方', '10000', 200, '99', 0, 'rehearsal', 'rehearsal'),
       (-1, 2, '貸方', '30000', 200, '99', 0, 'rehearsal', 'rehearsal');
UPDATE "仕訳" SET "仕訳状態" = '確定', "仕訳番号" = 'J-2099-00000' || (3 + "ID"),
    "確定者ID" = "入力者ID", "確定日時" = CURRENT_TIMESTAMP WHERE "ID" IN (-2, -1);
INSERT INTO "採番履歴データ" ("採番コード", "採番キー", "最終番号", "作成者", "更新者")
VALUES ('JOURNAL', '2099', 2, 'rehearsal', 'rehearsal');

INSERT INTO "月次勘定科目残高" ("決算期", "月度", "勘定科目コード", "決算仕訳フラグ", "月初残高", "借方金額", "貸方金額",
    "作成者", "更新者")
VALUES (2099, 1, '10000', 0, 1000, 200, 0, 'rehearsal', 'rehearsal'),
       (2099, 1, '30000', 0, 1000, 0, 200, 'rehearsal', 'rehearsal');

COMMIT;
