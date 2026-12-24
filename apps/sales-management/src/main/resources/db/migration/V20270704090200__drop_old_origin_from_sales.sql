-- 売上データの古い発生元の列（店頭販売ID・受注ID・出荷ID）を外し、新しい 2 列に制約を付ける（ADR-016、IT23 Bolt 89-1）。
-- 外す前の件数の確かめは、V20270704090150（PostgreSQL）で行った。列を外すと、その列の外部キーと一意制約と CHECK も消える（PostgreSQL）。H2 は複数の列にまたがる CHECK を自動では消さないので、\n-- H2 の移行（db/vendor/h2/V20270704090150）で先に外す。

ALTER TABLE "売上データ" DROP COLUMN "店頭販売ID";
ALTER TABLE "売上データ" DROP COLUMN "受注ID";
ALTER TABLE "売上データ" DROP COLUMN "出荷ID";

ALTER TABLE "売上データ" ADD CONSTRAINT "売上データ_発生元の組"
    CHECK (("発生元の伝票種別" IS NULL) = ("発生元の伝票番号" IS NULL));
ALTER TABLE "売上データ" ADD CONSTRAINT "売上データ_発生元の一意"
    UNIQUE ("発生元の伝票種別", "発生元の伝票番号");