package com.example.productionmanagement.master.datasource;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.shared.採番;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutor;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;

/** 番号の形、同時の発番、失敗したときの戻り（データモデル 3.3）。 */
@SpringBootTest
@WithMockUser("admin")
class 採番Test {

    /** DB は共有なので、テストごとに別の採番を使う。 */
    private final String コード = UUID.randomUUID().toString().substring(0, 20);

    @Autowired
    private 採番 発番;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TransactionTemplate transaction;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 採番を定義する() {
        jdbcTemplate.update("""
                INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者")
                VALUES (?, 'テスト', 'TS', 'SEQUENTIAL', 2, 'test', 'test')""", コード);
    }

    @Test
    void 接頭辞と桁をそろえた連番になる() {
        assertThat(発番.発番する(コード)).isEqualTo("TS-01");
        assertThat(発番.発番する(コード)).isEqualTo("TS-02");
    }

    @Test
    void 桁数を超えても続きの番号になる() {
        発番.発番する(コード);
        jdbcTemplate.update("UPDATE \"採番履歴データ\" SET \"最終番号\" = 99 WHERE \"採番コード\" = ?", コード);

        assertThat(発番.発番する(コード)).isEqualTo("TS-100");
    }

    @Test
    void 一つの処理の中で続けて発番しても番号が進む() {
        List<String> 番号 = transaction.execute(状態 -> List.of(発番.発番する(コード), 発番.発番する(コード)));

        assertThat(番号).containsExactly("TS-01", "TS-02");
    }

    @Test
    void 処理が失敗すると番号も戻る() {
        transaction.executeWithoutResult(状態 -> {
            発番.発番する(コード);
            状態.setRollbackOnly();
        });

        assertThat(発番.発番する(コード)).isEqualTo("TS-01");
    }

    @Test
    void 同時に発番しても重複しない() {
        try (ExecutorService 四本 = Executors.newFixedThreadPool(4)) {
            Executor 操作者を引き継ぐ = new DelegatingSecurityContextExecutor(四本);
            List<CompletableFuture<String>> 依頼 = IntStream.range(0, 20)
                    .mapToObj(番目 -> CompletableFuture.supplyAsync(() -> 発番.発番する(コード), 操作者を引き継ぐ))
                    .toList();

            assertThat(依頼.stream().map(CompletableFuture::join)).hasSize(20).doesNotHaveDuplicates();
        }
    }
}
