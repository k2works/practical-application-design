package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.顧客番号;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 店頭・EC の最終消費者。氏名と識別キー、案内可否を持つ。購買履歴と提案履歴は、顧客番号で参照し、集約に含めない。
 */
@AggregateRoot
public record 顧客(@Identity 顧客番号 顧客番号, 顧客名 顧客名, 顧客識別 識別, 案内可否 案内) {

    /** 案内可否を選ばずに作る顧客は、案内しない（不可）。 */
    public 顧客(顧客番号 顧客番号, 顧客名 顧客名, 顧客識別 識別) {
        this(顧客番号, 顧客名, 識別, 案内可否.不可);
    }

    public 顧客 案内可否を変える(案内可否 新しい値) {
        return new 顧客(顧客番号, 顧客名, 識別, 新しい値);
    }
}
