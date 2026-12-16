package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.shared.顧客の氏名の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** 顧客の氏名を、表示のために答える。ほかの顧客の情報は返さない。 */
@Service
public class 顧客の氏名の確認 implements 顧客の氏名の照会 {

    private final 顧客リポジトリ 顧客一覧;

    public 顧客の氏名の確認(顧客リポジトリ 顧客一覧) {
        this.顧客一覧 = 顧客一覧;
    }

    @Override
    public Optional<String> 氏名(顧客番号 顧客番号) {
        return 顧客一覧.顧客番号で探す(顧客番号).map(顧客 -> 顧客.顧客名().値());
    }
}
