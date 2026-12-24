package com.example.salesmanagement.database;

/**
 * 1 回の要求の計測値（種類、かかった時間、成功したか）。
 */
record 負荷の計測値(String 種類, long ミリ秒, boolean 成功) {
}
