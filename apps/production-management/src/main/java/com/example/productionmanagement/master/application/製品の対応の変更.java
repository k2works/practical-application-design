package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.製品の対応;
import com.example.productionmanagement.master.domain.製品の対応リポジトリ;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import com.example.productionmanagement.master.domain.顧客側製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 顧客側の製品コードと、自社の製品を対応づける（US-03）。 */
@Service
public class 製品の対応の変更 {

    private final 顧客リポジトリ 顧客の保管庫;
    private final 製品の対応リポジトリ 保管庫;

    public 製品の対応の変更(顧客リポジトリ 顧客の保管庫, 製品の対応リポジトリ 保管庫) {
        this.顧客の保管庫 = 顧客の保管庫;
        this.保管庫 = 保管庫;
    }

    @Transactional
    public void 対応づける(顧客コード 顧客, 製品の対応 対応, int 開いたときの版) {
        版を進める(顧客, 開いたときの版);
        if (!保管庫.対応づける(顧客, 対応)) {
            throw new 業務ルール違反("顧客側製品コード " + 対応.顧客側().値() + " は、すでに登録されています");
        }
    }

    /** 誤って登録した対応を直すときは、外してから登録し直す。 */
    @Transactional
    public void 外す(顧客コード 顧客, 顧客側製品コード 顧客側, int 開いたときの版) {
        版を進める(顧客, 開いたときの版);
        保管庫.外す(顧客, 顧客側);
    }

    private void 版を進める(顧客コード 顧客, int 開いたときの版) {
        if (!顧客の保管庫.版を進める(顧客, 開いたときの版)) {
            throw new 登録済み("ほかの人が先に変えました。いまの内容を確かめて、もう一度入力してください");
        }
    }
}
