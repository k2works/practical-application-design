package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文の要約の一覧;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** EC 出荷の画面に出す一覧（US-38）。顧客の個人情報は出さない。 */
@Service
public class EC出荷の照会 {

    private final EC注文リポジトリ 注文一覧;
    private final 梱包の照会 梱包;

    public EC出荷の照会(EC注文リポジトリ 注文一覧, 梱包の照会 梱包) {
        this.注文一覧 = 注文一覧;
        this.梱包 = 梱包;
    }

    @Transactional(readOnly = true)
    public 出荷の一覧 一覧() {
        EC注文の要約の一覧 すべて = 注文一覧.要約の一覧();
        return new 出荷の一覧(すべて.引当の対象(), すべて.統合待ち(), すべて.絞る(EC注文の状態.引当済), 梱包.梱包());
    }
}
