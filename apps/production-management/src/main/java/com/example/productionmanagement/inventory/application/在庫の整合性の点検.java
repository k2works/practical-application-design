package com.example.productionmanagement.inventory.application;

import com.example.productionmanagement.inventory.domain.在庫の点検;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.shared.監視の出来事;
import com.example.productionmanagement.shared.監視の記録;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 毎朝 6:30 に、在庫の数が合っていることを確かめる（運用要件 3）。 */
@Service
public class 在庫の整合性の点検 {

    private final 製品在庫リポジトリ 保管庫;
    private final 監視の記録 監視;

    public 在庫の整合性の点検(製品在庫リポジトリ 保管庫, 監視の記録 監視) {
        this.保管庫 = 保管庫;
        this.監視 = 監視;
    }

    @Scheduled(cron = "0 30 6 * * *", zone = "Asia/Tokyo")
    @Transactional(readOnly = true)
    public void 確かめる() {
        在庫の点検 結果 = 保管庫.点検する();
        if (結果.数が負() > 0) {
            監視.残す(監視の出来事.STOCK_INCONSISTENT);
        }
        if (結果.引当が超過() > 0) {
            監視.残す(監視の出来事.STOCK_SHORT);
        }
    }
}
