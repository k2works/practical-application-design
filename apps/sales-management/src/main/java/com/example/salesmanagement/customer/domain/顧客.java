package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.顧客番号;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 店頭・EC の最終消費者。氏名と識別キーを持つ。購買履歴と提案履歴は、顧客番号で参照し、集約に含めない。 */
@AggregateRoot
public record 顧客(@Identity 顧客番号 顧客番号, 顧客名 顧客名, 顧客識別 識別) {
}
