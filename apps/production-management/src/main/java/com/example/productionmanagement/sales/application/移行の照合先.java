package com.example.productionmanagement.sales.application;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.顧客一覧;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** 移行する受注残の顧客と製品を照らす、登録済みのマスタ。 */
@Component
public class 移行の照合先 {

    private final 顧客リポジトリ 顧客の保管庫;
    private final 製品リポジトリ 製品の保管庫;

    public 移行の照合先(顧客リポジトリ 顧客の保管庫, 製品リポジトリ 製品の保管庫) {
        this.顧客の保管庫 = 顧客の保管庫;
        this.製品の保管庫 = 製品の保管庫;
    }

    顧客一覧 顧客() {
        return 顧客の保管庫.すべての顧客();
    }

    Set<製品コード> 製品() {
        return 製品の保管庫.すべての製品().値().stream().map(製品::コード).collect(Collectors.toSet());
    }
}
