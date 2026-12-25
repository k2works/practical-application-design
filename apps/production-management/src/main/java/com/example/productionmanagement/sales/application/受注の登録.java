package com.example.productionmanagement.sales.application;

import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.受注の内容;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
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

    @Transactional
    public 受注 登録する(顧客 顧客, 受注の内容 内容) {
        LocalDate 今日 = LocalDate.now(時計);
        受注 登録した受注 = 受注.登録する(保管庫.受注番号を採番する(今日), 顧客, 今日, 内容);
        保管庫.登録する(登録した受注);
        return 登録した受注;
    }
}
