package com.example.salesmanagement.sales.datasource;

import java.time.LocalDate;

/** 赤伝を起こす指定。どの売上番号で、どの伝票から起こした売上を、いつ、誰が打ち消すか。 */
public record 赤伝の指定(String 番号, String 発生元の種別, String 発生元の番号, LocalDate 計上日, String 担当者コード) {
}
