-- 販売と売上の区分の型。定義の書き方だけが DB で違う。
CREATE TYPE "支払手段" AS ENUM ('現金', 'キャッシュレス');
CREATE TYPE "伝票区分" AS ENUM ('通常', '赤伝', '黒伝');
CREATE TYPE "売上ステータス" AS ENUM ('計上済', '請求済', '入金済', 'キャンセル');
