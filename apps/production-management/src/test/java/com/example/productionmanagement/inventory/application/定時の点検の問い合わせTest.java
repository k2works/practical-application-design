package com.example.productionmanagement.inventory.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.planning.domain.生産計画リポジトリ;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 定時の点検が使う問い合わせを、実際の DB で確かめる。 */
@SpringBootTest
class 定時の点検の問い合わせTest {

    @Autowired
    private 製品在庫リポジトリ 在庫の保管庫;

    @Autowired
    private 生産計画リポジトリ 計画の保管庫;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Tag("US-12-AC2")
    @Test
    void 在庫の点検と_確定の有無を読める() {
        assertThat(在庫の保管庫.点検する().数が負()).isNotNegative();
        assertThat(計画の保管庫.確定がある(LocalDateTime.of(2999, 1, 1, 0, 0))).isFalse();
    }
}
