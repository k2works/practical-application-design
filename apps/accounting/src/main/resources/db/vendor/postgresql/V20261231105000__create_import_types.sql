-- 取り込みの区分の型（データモデル 3.2、US-13）。
CREATE TYPE "取込種別" AS ENUM ('売上', '給与');
CREATE TYPE "取込状態" AS ENUM ('取込済', '取消');
