package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.顧客;
import com.example.salesmanagement.shared.提案の記録の一覧;
import com.example.salesmanagement.shared.購買履歴;

/** 顧客の詳細。基本情報と、直近の購買履歴。 */
public record 顧客の詳細(顧客 顧客, 購買履歴 購買履歴, boolean 初回, 提案の記録の一覧 提案) {
}
