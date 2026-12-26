package com.example.productionmanagement.shipping.application;

import com.example.productionmanagement.master.domain.顧客リポジトリ;
import com.example.productionmanagement.master.domain.顧客一覧;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shipping.domain.出荷リポジトリ;
import com.example.productionmanagement.shipping.domain.出荷待ち;
import com.example.productionmanagement.shipping.domain.出荷待ち一覧;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 出荷の指示を待っている受注明細の照会。 */
@Service
public class 出荷待ちの照会 {

    private static final int 知らせる日数 = 7;

    private final 出荷リポジトリ 出荷の保管庫;
    private final 製品リポジトリ 製品の保管庫;
    private final 顧客リポジトリ 顧客の保管庫;
    private final Clock 時計;

    public 出荷待ちの照会(出荷リポジトリ 出荷の保管庫, 製品リポジトリ 製品の保管庫,
            顧客リポジトリ 顧客の保管庫, Clock 時計) {
        this.出荷の保管庫 = 出荷の保管庫;
        this.製品の保管庫 = 製品の保管庫;
        this.顧客の保管庫 = 顧客の保管庫;
        this.時計 = 時計;
    }

    @Transactional(readOnly = true)
    public 出荷待ち一覧 一覧() {
        return 出荷の保管庫.出荷待ちの一覧();
    }

    @Transactional(readOnly = true)
    public Optional<出荷待ち> 一つ(受注明細番号 番号) {
        return 出荷の保管庫.出荷待ちを読む(番号);
    }

    @Transactional(readOnly = true)
    public 製品一覧 製品() {
        return 製品の保管庫.すべての製品();
    }

    public LocalDate 今日() {
        return LocalDate.now(時計);
    }

    /** 納期が近いのに引当のない明細。納期の危うい順。 */
    @Transactional(readOnly = true)
    public 出荷待ち一覧 納期が近い未引当() {
        return 出荷の保管庫.未引当の明細(今日().plusDays(知らせる日数));
    }

    @Transactional(readOnly = true)
    public 顧客一覧 顧客() {
        return 顧客の保管庫.すべての顧客();
    }
}
