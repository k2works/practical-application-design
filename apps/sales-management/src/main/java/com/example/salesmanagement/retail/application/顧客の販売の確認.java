package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.shared.顧客の販売の照会;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.stereotype.Component;

/** 提案が引き継ぐ販売が、その顧客の販売かを答える。提案のコンテキストへの窓口（ADR-015）。 */
@Component
public class 顧客の販売の確認 implements 顧客の販売の照会 {

    private final 店頭販売リポジトリ 販売一覧;

    public 顧客の販売の確認(店頭販売リポジトリ 販売一覧) {
        this.販売一覧 = 販売一覧;
    }

    @Override
    public boolean 顧客の販売である(String 店頭販売番号, 顧客番号 顧客) {
        return 販売一覧.顧客の販売である(店頭販売番号, 顧客);
    }
}
