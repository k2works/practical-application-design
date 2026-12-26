package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.製品の対応リポジトリ;
import com.example.productionmanagement.master.domain.製品の対応一覧;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import com.example.productionmanagement.master.domain.顧客一覧;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 顧客と、顧客別製品コードの照会。 */
@Service
public class 顧客の照会 {

    private final 顧客リポジトリ 保管庫;
    private final 製品の対応リポジトリ 対応の保管庫;

    public 顧客の照会(顧客リポジトリ 保管庫, 製品の対応リポジトリ 対応の保管庫) {
        this.保管庫 = 保管庫;
        this.対応の保管庫 = 対応の保管庫;
    }

    @Transactional(readOnly = true)
    public 顧客一覧 すべての顧客() {
        return 保管庫.すべての顧客();
    }

    @Transactional(readOnly = true)
    public 製品の対応一覧 製品の対応(顧客コード コード) {
        return 対応の保管庫.顧客の対応(コード);
    }
}
