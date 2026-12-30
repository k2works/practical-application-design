package com.example.accounting.closing.application;

import com.example.accounting.period.domain.会計期間;

/** 締めの対象の期間と、その年度の名称。 */
public record 締めの対象(String 年度の名称, 会計期間 期間) {
}
