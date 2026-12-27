package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.shared.EC購買履歴の照会;
import com.example.salesmanagement.shared.購買の記録;
import com.example.salesmanagement.shared.購買履歴;
import com.example.salesmanagement.shared.購買履歴の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Comparator;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

/** 顧客の購買履歴。店頭販売と EC の購買を、日付の新しい順に混ぜて、直近の件数に切る。 */
@Component
class 購買の履歴 {

    private final 購買履歴の照会 店頭;
    private final EC購買履歴の照会 EC;

    購買の履歴(購買履歴の照会 店頭, EC購買履歴の照会 EC) {
        this.店頭 = 店頭;
        this.EC = EC;
    }

    購買履歴 照会する(顧客番号 番号, int 件数) {
        return new 購買履歴(Stream.concat(店頭.照会する(番号, 件数).記録().stream(), EC.照会する(番号, 件数).記録().stream())
                .sorted(Comparator.comparing(購買の記録::販売日).reversed())
                .limit(件数)
                .toList());
    }

    /** 取り消していない店頭の購買も、出荷済の EC の購買も無い顧客か。 */
    boolean 初回である(顧客番号 番号) {
        return 店頭.初回である(番号) && !EC.購買がある(番号);
    }
}
