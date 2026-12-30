package com.example.productionmanagement.quality.application;

import com.example.productionmanagement.quality.domain.不良;
import com.example.productionmanagement.quality.domain.不良の傾向一覧;
import com.example.productionmanagement.quality.domain.不良の残り一覧;
import com.example.productionmanagement.quality.domain.不良の残り;
import com.example.productionmanagement.quality.domain.不良リポジトリ;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 検査の不良内容を記録し、傾向を見る（US-53）。 */
@Service
public class 不良の記録と照会 {

    private final 不良リポジトリ 保管庫;
    private final Clock 時計;

    public 不良の記録と照会(不良リポジトリ 保管庫, Clock 時計) {
        this.保管庫 = 保管庫;
        this.時計 = 時計;
    }

    @Transactional(readOnly = true)
    public 不良の残り一覧 記録を待つ検査() {
        return 保管庫.記録を待つ検査();
    }

    /** 直近 6 か月に検査した不良。 */
    @Transactional(readOnly = true)
    public 不良の傾向一覧 傾向() {
        return 保管庫.傾向(LocalDate.now(時計).minusMonths(6));
    }

    @Transactional
    public void 記録する(不良 記録) {
        不良の残り 残り = 保管庫.押さえて読む(記録.検査())
                .orElseThrow(() -> new 業務ルール違反("検査を選び直してください"));
        if (保管庫.記録済みの要求(記録.要求())) {
            return;
        }
        残り.確かめる(記録.内容().数量());
        保管庫.記録する(記録);
    }
}
