package com.example.productionmanagement.diemaking.datasource;

import java.time.LocalDate;

record 記録の行(String 区分, LocalDate 日付, String 内容, String 発生元, String 工程, Integer 追加日数) {
}
