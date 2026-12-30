package com.example.productionmanagement.demand.datasource;

import java.time.LocalDate;

record ロット済の行(String 製品コード, LocalDate 月, int 数量) {
}
