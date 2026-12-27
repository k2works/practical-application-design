package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセル;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセルリポジトリ;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/** 出荷後にキャンセルが来たことを、いまの日時で記録する（再送は何もしない）。 */
@Component
class 出荷後キャンセルの記録 {

    private final 出荷後キャンセルリポジトリ 保管庫;
    private final Clock 時計;

    出荷後キャンセルの記録(出荷後キャンセルリポジトリ 保管庫, Clock 時計) {
        this.保管庫 = 保管庫;
        this.時計 = 時計;
    }

    void 記録する(EC注文番号 番号) {
        保管庫.記録する(new 出荷後キャンセル(番号, LocalDateTime.now(時計)));
    }
}
