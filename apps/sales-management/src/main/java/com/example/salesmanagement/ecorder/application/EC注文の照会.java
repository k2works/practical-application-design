package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC商品コードの一覧;
import com.example.salesmanagement.ecorder.domain.EC商品対応の一覧;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文の要約の一覧;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 画面に出す EC 注文と対応表の照会。顧客の個人情報は返さない。 */
@Service
@Transactional(readOnly = true)
public class EC注文の照会 {

    private final EC注文リポジトリ 注文一覧;
    private final EC商品対応リポジトリ 対応表;

    public EC注文の照会(EC注文リポジトリ 注文一覧, EC商品対応リポジトリ 対応表) {
        this.注文一覧 = 注文一覧;
        this.対応表 = 対応表;
    }

    public EC注文の要約の一覧 注文の一覧() {
        return 注文一覧.要約の一覧();
    }

    public EC商品コードの一覧 未対応の商品() {
        return 注文一覧.未対応の商品();
    }

    public EC商品対応の一覧 現在の対応() {
        return 対応表.現在の対応();
    }
}
