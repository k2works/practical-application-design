package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.製品の対応;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.顧客側製品コード;
import java.util.Objects;

/** 顧客別製品コードの画面で入力された値。送られなかった項目は、空として扱う。 */
public record 製品の対応の入力(String clientCode, String product, Integer version) {

    public 製品の対応の入力 {
        clientCode = Objects.requireNonNullElse(clientCode, "");
        product = Objects.requireNonNullElse(product, "");
        version = Objects.requireNonNullElse(version, 0);
    }

    製品の対応 対応(製品一覧 選べる製品) {
        return new 製品の対応(顧客側製品コード.新しく付ける(clientCode), 選べる製品.選ぶ(new 製品コード(product)).コード());
    }
}
