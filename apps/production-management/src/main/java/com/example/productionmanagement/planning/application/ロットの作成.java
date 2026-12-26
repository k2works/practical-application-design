package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.planning.domain.ロットの計画;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 不足している受注明細に応えるロットと、見込のロットを作る。 */
@Service
public class ロットの作成 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 受注明細の計画 明細の計画;
    private final 製品リポジトリ 製品の保管庫;
    private final Clock 時計;

    public ロットの作成(生産ロットリポジトリ ロットの保管庫, 受注明細の計画 明細の計画, 製品リポジトリ 製品の保管庫,
            Clock 時計) {
        this.ロットの保管庫 = ロットの保管庫;
        this.明細の計画 = 明細の計画;
        this.製品の保管庫 = 製品の保管庫;
        this.時計 = 時計;
    }

    /** 1 つの受注明細の、割り当て待ちの数をすべて作る。2 度目は、受注明細の状態で断る。 */
    @Transactional
    public 生産ロット 作る(受注明細番号 番号) {
        return 登録する(明細の計画.残りを充てる(番号), new 確定要求ID(UUID.randomUUID()));
    }

    /** 数と受注明細を決めて作る。見込だけのロットもあるので、送り直しは要求の番号で断る。 */
    @Transactional
    public 生産ロット 作る(ロットの計画 計画, 確定要求ID 要求) {
        明細の計画.充てる(計画);
        return 登録する(計画, 要求);
    }

    private 生産ロット 登録する(ロットの計画 計画, 確定要求ID 要求) {
        LocalDate 今日 = LocalDate.now(時計);
        生産ロット ロット = 生産ロット.作る(ロットの保管庫.ロット番号を採番する(今日), 今日, 計画,
                製品の保管庫.標準工程(計画.製品()));
        ロットの保管庫.登録する(ロット, 要求);
        return ロット;
    }
}
