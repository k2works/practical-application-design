package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.planning.domain.生産計画リポジトリ;
import com.example.productionmanagement.shared.監視の出来事;
import com.example.productionmanagement.shared.監視の記録;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 月曜 11:00 に、その週に計画を確定したことを確かめる（運用要件 4.2）。 */
@Service
public class 月曜の確定の点検 {

    private final 生産計画リポジトリ 保管庫;
    private final 監視の記録 監視;
    private final Clock 時計;

    public 月曜の確定の点検(生産計画リポジトリ 保管庫, 監視の記録 監視, Clock 時計) {
        this.保管庫 = 保管庫;
        this.監視 = 監視;
        this.時計 = 時計;
    }

    @Scheduled(cron = "0 0 11 * * MON", zone = "Asia/Tokyo")
    @Transactional(readOnly = true)
    public void 確かめる() {
        if (!保管庫.確定がある(LocalDate.now(時計).with(DayOfWeek.MONDAY).atStartOfDay())) {
            監視.残す(監視の出来事.PLAN_UNCONFIRMED);
        }
    }
}
