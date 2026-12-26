package com.example.productionmanagement.shipping.application;

import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.shipping.domain.出荷の状況;
import com.example.productionmanagement.shipping.domain.出荷の状況一覧;
import com.example.productionmanagement.shipping.domain.出荷リポジトリ;
import com.example.productionmanagement.shipping.domain.出荷番号;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 指示した出荷の照会。 */
@Service
public class 出荷の照会 {

    private final 出荷リポジトリ 出荷の保管庫;
    private final 製品リポジトリ 製品の保管庫;
    private final Clock 時計;

    public 出荷の照会(出荷リポジトリ 出荷の保管庫, 製品リポジトリ 製品の保管庫, Clock 時計) {
        this.出荷の保管庫 = 出荷の保管庫;
        this.製品の保管庫 = 製品の保管庫;
        this.時計 = 時計;
    }

    @Transactional(readOnly = true)
    public 出荷の状況一覧 納品待ち() {
        return 出荷の保管庫.納品待ちの一覧();
    }

    @Transactional(readOnly = true)
    public Optional<出荷の状況> 一つ(出荷番号 番号) {
        return 出荷の保管庫.状況(番号);
    }

    @Transactional(readOnly = true)
    public 製品一覧 製品() {
        return 製品の保管庫.すべての製品();
    }

    public LocalDate 今日() {
        return LocalDate.now(時計);
    }
}
