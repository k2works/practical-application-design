package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文の要約の一覧;

/** 統合待ち（取込済で、顧客を結んでいない）の注文と、統合済み（顧客を結んだ）の注文。 */
public record 統合の一覧(EC注文の要約の一覧 待ち, EC注文の要約の一覧 済み) {
}
