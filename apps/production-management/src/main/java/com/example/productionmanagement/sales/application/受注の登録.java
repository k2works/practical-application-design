package com.example.productionmanagement.sales.application;

import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.sales.domain.似た受注明細;
import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.受注の内容;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.確かめた重複;
import com.example.productionmanagement.shared.登録済み;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 受注を登録する。受注日は、登録した日にする。 */
@Service
public class 受注の登録 {

    private final 受注リポジトリ 保管庫;
    private final Clock 時計;

    public 受注の登録(受注リポジトリ 保管庫, Clock 時計) {
        this.保管庫 = 保管庫;
        this.時計 = 時計;
    }

    /** 番号を先に取るので、同時に押された登録は順に進み、後の登録は先の受注を重複として見つける。 */
    @Transactional
    public 受注 登録する(顧客 顧客, 受注の内容 内容, 確かめた重複 確かめた) {
        LocalDate 今日 = LocalDate.now(時計);
        受注 登録した受注 = 受注.登録する(保管庫.受注番号を採番する(今日), 顧客, 今日, 内容);
        if (保管庫.似た受注明細(顧客.コード(), 内容.明細()).確かめていないものがある(確かめた)) {
            throw new 登録済み("同じ顧客・製品・納品指定日の受注が、すでにあります。追加の受注かどうかを確かめてください");
        }
        保管庫.登録する(登録した受注);
        return 登録した受注;
    }

    @Transactional(readOnly = true)
    public 似た受注明細 似た受注明細(顧客 顧客, 受注の内容 内容) {
        return 保管庫.似た受注明細(顧客.コード(), 内容.明細());
    }
}
