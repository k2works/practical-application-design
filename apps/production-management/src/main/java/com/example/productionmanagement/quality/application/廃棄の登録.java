package com.example.productionmanagement.quality.application;

import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.受注明細の数え直し;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.quality.domain.不合格の処置;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 不合格の分を廃棄して、ロットを検査済にする。足りなくなる受注明細は、不足に戻す。 */
@Service
public class 廃棄の登録 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 検査の記録 記録;
    private final 受注明細の数え直し 数え直し;
    private final Clock 時計;

    public 廃棄の登録(生産ロットリポジトリ ロットの保管庫, 検査の記録 記録, 受注明細の数え直し 数え直し, Clock 時計) {
        this.ロットの保管庫 = ロットの保管庫;
        this.記録 = 記録;
        this.数え直し = 数え直し;
        this.時計 = 時計;
    }

    @Transactional
    public 不合格の処置 廃棄する(ロット番号 番号, String 理由, 確定要求ID 要求) {
        生産ロット ロット = ロットの保管庫.押さえて読む(番号).orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
        ロットの保管庫.状態を保存する(ロット.廃棄して閉じる());
        数え直し.数え直す(ロット.対応());
        return 記録.廃棄を残す(番号, LocalDateTime.now(時計), 理由, 要求);
    }
}
