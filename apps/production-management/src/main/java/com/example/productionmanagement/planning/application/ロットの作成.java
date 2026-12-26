package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 不足している受注明細から、生産ロットを作る。 */
@Service
public class ロットの作成 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 受注リポジトリ 受注の保管庫;
    private final 製品リポジトリ 製品の保管庫;
    private final Clock 時計;

    public ロットの作成(生産ロットリポジトリ ロットの保管庫, 受注リポジトリ 受注の保管庫, 製品リポジトリ 製品の保管庫,
            Clock 時計) {
        this.ロットの保管庫 = ロットの保管庫;
        this.受注の保管庫 = 受注の保管庫;
        this.製品の保管庫 = 製品の保管庫;
        this.時計 = 時計;
    }

    /** 受注明細を先に押さえるので、2 人が同時に作っても、後の人は計画済と分かる。 */
    @Transactional
    public 生産ロット 作る(受注明細番号 番号) {
        受注明細 計画する明細 = 受注の保管庫.押さえて読む(番号)
                .orElseThrow(() -> new 業務ルール違反("受注明細を選んでください"))
                .計画済にする();
        LocalDate 今日 = LocalDate.now(時計);
        生産ロット ロット = 生産ロット.作る(ロットの保管庫.ロット番号を採番する(今日), 今日, 計画する明細,
                製品の保管庫.標準工程(計画する明細.製品コード()));
        ロットの保管庫.登録する(ロット);
        受注の保管庫.状態を保存する(計画する明細);
        return ロット;
    }
}
