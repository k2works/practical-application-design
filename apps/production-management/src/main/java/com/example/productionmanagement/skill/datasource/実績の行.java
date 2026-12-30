package com.example.productionmanagement.skill.datasource;

import java.time.LocalDate;

record 実績の行(int 番号, LocalDate 実施日, String 内容, String 工程) {
}
