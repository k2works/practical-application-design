package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.税率区分;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 日付ごとの消費税率。
 */
@FunctionalInterface
@Repository
public interface 消費税率リポジトリ {

    BigDecimal 税率(税率区分 税率区分, LocalDate 指定日);
}
