package com.example.productionmanagement.quality.application;

import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.受注明細の数え直し;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.quality.domain.不合格の処置;
import com.example.productionmanagement.quality.domain.処置の依頼;
import com.example.productionmanagement.quality.domain.処置区分;
import com.example.productionmanagement.quality.domain.検査;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 不合格の分の扱いを決める。廃棄はロットを検査済にし、手直しは最後の工程に戻す。 */
@Service
public class 処置の登録 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 検査の記録 記録;
    private final 受注明細の数え直し 数え直し;
    private final Clock 時計;

    public 処置の登録(生産ロットリポジトリ ロットの保管庫, 検査の記録 記録, 受注明細の数え直し 数え直し, Clock 時計) {
        this.ロットの保管庫 = ロットの保管庫;
        this.記録 = 記録;
        this.数え直し = 数え直し;
        this.時計 = 時計;
    }

    /** 足りなくなる受注明細は、不足に戻す。 */
    @Transactional
    public 不合格の処置 廃棄する(ロット番号 番号, 処置の依頼 依頼) {
        生産ロット ロット = 押さえて読む(番号);
        ロットの保管庫.状態を保存する(ロット.廃棄して閉じる());
        数え直し.数え直す(ロット.対応());
        検査 対象 = 記録.最後の検査(番号);
        return 記録.処置を残す(対象, 不合格の処置.作る(対象, 処置区分.廃棄, LocalDateTime.now(時計), 依頼));
    }

    @Transactional
    public 不合格の処置 手直しする(ロット番号 番号, 処置の依頼 依頼) {
        生産ロット ロット = 押さえて読む(番号);
        検査 対象 = 記録.最後の検査(番号);
        ロットの保管庫.状態を保存する(ロット.手直しに戻す(対象.内容().数().不合格()));
        return 記録.処置を残す(対象, 不合格の処置.作る(対象, 処置区分.手直し, LocalDateTime.now(時計), 依頼));
    }

    private 生産ロット 押さえて読む(ロット番号 番号) {
        return ロットの保管庫.押さえて読む(番号).orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
    }
}
