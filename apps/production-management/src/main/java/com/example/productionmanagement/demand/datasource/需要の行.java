package com.example.productionmanagement.demand.datasource;

import java.time.LocalDate;

record 需要の行(String 製品コード, LocalDate 月, int 予測数, Integer 数量, Integer 根拠予測数, int 版) {
}
