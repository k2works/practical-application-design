-- 商品の区分の型。定義の書き方だけが DB で違う。
CREATE TYPE "会計区分" AS ENUM ('商品', '製品', 'サービス', '諸口');
CREATE TYPE "販売単位" AS ENUM ('計量売り', '個数売り', '仕様売り');
CREATE TYPE "温度帯" AS ENUM ('冷蔵', '冷凍', '常温');
CREATE TYPE "円未満丸め" AS ENUM ('切り捨て', '切り上げ', '四捨五入');
CREATE TYPE "税区分" AS ENUM ('外税', '内税', '非課税');
CREATE TYPE "販路" AS ENUM ('直営小売', 'EC', '卸売');
