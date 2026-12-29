package com.example.productionmanagement.material.application;

import com.example.productionmanagement.material.domain.資材の払出;
import com.example.productionmanagement.production.domain.完了が記録された;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** 工程の完了と同じ処理の中で、資材を払い出す（US-45）。 */
@Service
public class 完了の払出 {

    private final 資材の払出 払出;
    private final Clock clock;

    public 完了の払出(資材の払出 払出, Clock clock) {
        this.払出 = 払出;
        this.clock = clock;
    }

    @EventListener
    public void 払い出す(完了が記録された 出来事) {
        LocalDateTime 今 = LocalDateTime.now(clock);
        出来事.訂正元().ifPresent(元 -> 払出.戻す(元.値(), 今));
        払出.払い出す(出来事.実績().値(), 今);
    }
}
