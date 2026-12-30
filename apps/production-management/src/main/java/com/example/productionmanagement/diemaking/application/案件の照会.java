package com.example.productionmanagement.diemaking.application;

import com.example.productionmanagement.diemaking.domain.案件の記録一覧;
import com.example.productionmanagement.diemaking.domain.案件番号;
import com.example.productionmanagement.diemaking.domain.金型案件;
import com.example.productionmanagement.diemaking.domain.金型案件リポジトリ;
import com.example.productionmanagement.diemaking.domain.金型案件一覧;
import com.example.productionmanagement.master.domain.担当者リポジトリ;
import com.example.productionmanagement.master.domain.担当者一覧;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 金型製作案件の一覧と内容（US-47）。 */
@Service
public class 案件の照会 {

    private final 金型案件リポジトリ 保管庫;
    private final 担当者リポジトリ 担当者の保管庫;
    private final 製品リポジトリ 製品の保管庫;
    private final Clock clock;

    public 案件の照会(金型案件リポジトリ 保管庫, 担当者リポジトリ 担当者の保管庫, 製品リポジトリ 製品の保管庫, Clock clock) {
        this.保管庫 = 保管庫;
        this.担当者の保管庫 = 担当者の保管庫;
        this.製品の保管庫 = 製品の保管庫;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public 金型案件一覧 一覧() {
        return 保管庫.すべての案件();
    }

    @Transactional(readOnly = true)
    public 金型案件 案件(案件番号 番号) {
        return 保管庫.探す(番号).orElseThrow(() -> new 業務ルール違反("案件がありません"));
    }

    @Transactional(readOnly = true)
    public 案件の記録一覧 記録(案件番号 番号) {
        return 保管庫.記録(番号);
    }

    @Transactional(readOnly = true)
    public 担当者一覧 担当者() {
        return 担当者の保管庫.有効な担当者(今日());
    }

    @Transactional(readOnly = true)
    public 製品一覧 製品() {
        return 製品の保管庫.すべての製品().使える製品();
    }

    public LocalDate 今日() {
        return LocalDate.now(clock);
    }
}
