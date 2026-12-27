package com.example.productionmanagement.inventory.application;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.productionmanagement.inventory.domain.在庫の点検;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.shared.監視の出来事;
import com.example.productionmanagement.shared.監視の記録;
import org.junit.jupiter.api.Test;

class 在庫の整合性の点検Test {

    private final 製品在庫リポジトリ 保管庫 = mock(製品在庫リポジトリ.class);
    private final 監視の記録 監視 = mock(監視の記録.class);
    private final 在庫の整合性の点検 点検 = new 在庫の整合性の点検(保管庫, 監視);

    @Test
    void 合っていれば何も残さない() {
        when(保管庫.点検する()).thenReturn(new 在庫の点検(0, 0));

        点検.確かめる();

        verifyNoInteractions(監視);
    }

    @Test
    void 数が負の在庫と_引当が超える在庫を_別の出来事として残す() {
        when(保管庫.点検する()).thenReturn(new 在庫の点検(1, 2));

        点検.確かめる();

        verify(監視).残す(監視の出来事.STOCK_INCONSISTENT);
        verify(監視).残す(監視の出来事.STOCK_SHORT);
    }
}
