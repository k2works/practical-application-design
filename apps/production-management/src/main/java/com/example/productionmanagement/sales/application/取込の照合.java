package com.example.productionmanagement.sales.application;

import com.example.productionmanagement.master.domain.発注方式;
import com.example.productionmanagement.master.domain.顧客一覧;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import com.example.productionmanagement.master.domain.製品の対応リポジトリ;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.sales.domain.取込の検証;
import com.example.productionmanagement.sales.domain.発注ファイル;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

/** 発注ファイルを、いまのマスタで確かめる。 */
@Component
public class 取込の照合 {

    private final 顧客リポジトリ 顧客の保管庫;
    private final 製品の対応リポジトリ 対応の保管庫;
    private final 製品リポジトリ 製品の保管庫;
    private final Clock 時計;

    public 取込の照合(顧客リポジトリ 顧客の保管庫, 製品の対応リポジトリ 対応の保管庫, 製品リポジトリ 製品の保管庫, Clock 時計) {
        this.顧客の保管庫 = 顧客の保管庫;
        this.対応の保管庫 = 対応の保管庫;
        this.製品の保管庫 = 製品の保管庫;
        this.時計 = 時計;
    }

    顧客一覧 週次発注の顧客() {
        return 顧客の保管庫.すべての顧客().発注方式で絞る(発注方式.週次発注);
    }

    LocalDate 今日() {
        return LocalDate.now(時計);
    }

    取込の検証 確かめる(顧客 顧客, 発注ファイル ファイル) {
        return 取込の検証.確かめる(ファイル, new 取込の検証.照合先(
                対応の保管庫.顧客の対応(顧客.コード()), 製品の保管庫.すべての製品(), 今日()));
    }
}
