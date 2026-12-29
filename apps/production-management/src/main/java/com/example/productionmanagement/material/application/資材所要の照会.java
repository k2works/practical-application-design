package com.example.productionmanagement.material.application;

import com.example.productionmanagement.material.domain.所要一覧;
import com.example.productionmanagement.material.domain.発注残一覧;
import com.example.productionmanagement.material.domain.在庫一覧;
import com.example.productionmanagement.material.domain.資材所要リポジトリ;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 資材の所要と不足を調べる（US-44）。 */
@Service
public class 資材所要の照会 {

    private final 資材所要リポジトリ 保管庫;
    private final Clock clock;

    public 資材所要の照会(資材所要リポジトリ 保管庫, Clock clock) {
        this.保管庫 = 保管庫;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public 所要一覧 所要() {
        return 保管庫.所要(LocalDate.now(clock).with(DayOfWeek.MONDAY));
    }

    @Transactional(readOnly = true)
    public 在庫一覧 在庫() {
        return 保管庫.在庫();
    }

    @Transactional(readOnly = true)
    public 発注残一覧 発注残() {
        return 保管庫.発注残();
    }
}
