package com.example.productionmanagement.production.datasource;

/** ロットの、完了した工程でいちばん少ない加工数。 */
public record 出来高の行(String 作業指示番号, int できた数) {
}
