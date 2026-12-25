-- 区分の型。定義の書き方だけが DB で違うので、ここだけを分ける（表の定義は db/migration で共通）。
CREATE TYPE "操作種別" AS ENUM ('INSERT', 'UPDATE', 'DELETE');
