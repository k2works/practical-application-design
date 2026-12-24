package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.shared.仕入先の一覧;
import com.example.salesmanagement.shared.仕入先の照会;
import org.springframework.stereotype.Service;

/** 仕入先の一覧を答える。ほかのコンテキストが、取引先の表を読まずに選ばせるための口。 */
@Service
public class 仕入先の確認 implements 仕入先の照会 {

    private final 顧客リポジトリ 顧客一覧;

    public 仕入先の確認(顧客リポジトリ 顧客一覧) {
        this.顧客一覧 = 顧客一覧;
    }

    @Override
    public 仕入先の一覧 一覧() {
        return 顧客一覧.仕入先の一覧();
    }
}
