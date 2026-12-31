package com.example.accounting.closing.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.決算期;
import com.example.accounting.testsupport.仕訳の例;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 締めの申請と、下書きの保存が同時に進んだときの振る舞い。データベースごとに確かめる。 */
interface 締めの申請の契約 {

    操作者 経理 = new 操作者("keiri");

    下書きの保存 保存();

    締めの申請 申請();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 期首残高がない最初の月は_承知しなければ申請できない() {
        var 対象 = new 会計期間ID(new 決算期(2027), new 月度(1));
        締めの申請 申請器 = 申請();

        assertThatThrownBy(() -> 申請器.申請する(対象, false, 経理))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("期首残高が登録されていません");
        申請器.申請する(対象, true, 経理);

        assertThat(jdbcTemplate().queryForObject("SELECT COUNT(*) FROM \"会計期間履歴データ\"", Integer.class))
                .isOne();
    }

    @Test
    default void 保存の途中に届いた申請は_保存の後に回って未確定を見て断る() {
        var 保存器 = 保存();
        var 申請器 = 申請();
        var 対象 = new 会計期間ID(new 決算期(2027), new 月度(1));
        TransactionTemplate 保存中 = new TransactionTemplate(
                new DataSourceTransactionManager(Objects.requireNonNull(jdbcTemplate().getDataSource())));

        try (ExecutorService 実行 = Executors.newSingleThreadExecutor()) {
            Future<?> 応答 = 保存中.execute(状態 -> {
                保存器.保存する(new 保存要求ID(UUID.randomUUID().toString()),
                        仕訳の例.税込の売上("2027-04-10", 1_000), 経理);
                Future<?> 途中 = 実行.submit(() -> 申請器.申請する(対象, true, 経理));
                assertThatThrownBy(() -> 途中.get(500, TimeUnit.MILLISECONDS)).isInstanceOf(TimeoutException.class);
                return 途中;
            });
            assertThatThrownBy(応答::get).hasCauseInstanceOf(業務ルール違反.class)
                    .hasMessageContaining("未確定の仕訳が 1 件あります");
        }

        assertThat(jdbcTemplate().queryForObject("SELECT COUNT(*) FROM \"会計期間履歴データ\"", Integer.class))
                .isZero();
    }
}
