package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.shared.顧客の存在の照会;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.stereotype.Service;

/** 顧客が登録されているかを答える。顧客の中身は返さない。 */
@Service
public class 顧客の存在の確認 implements 顧客の存在の照会 {

    private final 顧客リポジトリ 顧客一覧;

    public 顧客の存在の確認(顧客リポジトリ 顧客一覧) {
        this.顧客一覧 = 顧客一覧;
    }

    @Override
    public boolean 存在する(顧客番号 顧客番号) {
        return 顧客一覧.顧客番号で探す(顧客番号).isPresent();
    }
}
