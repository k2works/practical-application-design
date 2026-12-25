-- 区分の型。定義の書き方だけが DB で違うので、ここだけを分ける（表の定義は db/migration で共通）。
CREATE TYPE "BSPL区分" AS ENUM ('BS', 'PL');
CREATE TYPE "貸借区分" AS ENUM ('借方', '貸方');
CREATE TYPE "取引要素区分" AS ENUM ('資産', '負債', '資本', '収益', '費用');
CREATE TYPE "集計区分" AS ENUM ('見出科目', '集計科目', '計上科目');
CREATE TYPE "費用区分" AS ENUM ('変動費', '固定費', '対象外');
CREATE TYPE "消費税区分" AS ENUM ('課税', '非課税', '免税', '不課税', '対象外');
CREATE TYPE "取引種別" AS ENUM ('売上', '仕入', '対象外');
CREATE TYPE "仕訳行貸借区分" AS ENUM ('借方', '貸方');
CREATE TYPE "仕訳区分" AS ENUM ('通常', '取込', '決算整理', '償却', '訂正', '期首残高', '年次');
CREATE TYPE "仕訳状態" AS ENUM ('下書き', '確定');
CREATE TYPE "会計年度状態" AS ENUM ('稼働中', '年次確定');
CREATE TYPE "会計期間状態" AS ENUM ('記帳可', '締め申請中', '締め済', '年次確定');
CREATE TYPE "取引先区分" AS ENUM ('取り扱い店', 'OEM 委託先', '仕入先', 'その他');
CREATE TYPE "役割" AS ENUM ('経理担当者', '管理部門の責任者', '社長', '企画・開発担当者', '販売担当者', '税理士');
CREATE TYPE "利用者状態" AS ENUM ('有効', '停止');
