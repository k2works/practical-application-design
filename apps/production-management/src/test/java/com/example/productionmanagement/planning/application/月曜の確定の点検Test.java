package com.example.productionmanagement.planning.application;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.productionmanagement.planning.domain.生産計画リポジトリ;
import com.example.productionmanagement.shared.監視の出来事;
import com.example.productionmanagement.shared.監視の記録;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class 月曜の確定の点検Test {

    private final 生産計画リポジトリ 保管庫 = mock(生産計画リポジトリ.class);
    private final 監視の記録 監視 = mock(監視の記録.class);
    // 2026-12-30（水）から見ると、週の始めは 12-28（月）の 0 時
    private final 月曜の確定の点検 点検 = new 月曜の確定の点検(保管庫, 監視,
            Clock.fixed(Instant.parse("2026-12-30T02:00:00Z"), ZoneId.of("Asia/Tokyo")));
    private final LocalDateTime 週の始め = LocalDateTime.of(2026, 12, 28, 0, 0);

    @Test
    void 今週の記録があれば何も残さない() {
        when(保管庫.確定がある(週の始め)).thenReturn(true);

        点検.確かめる();

        verifyNoInteractions(監視);
    }

    @Tag("US-11-AC1")
    @Test
    void 今週の記録がなければ残す() {
        点検.確かめる();

        verify(監視).残す(監視の出来事.PLAN_UNCONFIRMED);
    }
}
