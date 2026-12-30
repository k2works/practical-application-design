package com.example.accounting.testsupport;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 締めの申請が会計期間の行を押さえている最中に、別の操作を走らせる（テスト戦略 C-7）。 */
public final class 締めの割り込み {

    private 締めの割り込み() {
    }

    /** 操作は締めの申請が終わるまで待ち、締め申請中を見て断られる。 */
    public static void 申請の後に回って断られる(JdbcTemplate jdbc, int 月度, Callable<?> 操作,
            Class<? extends Throwable> 断り方) {
        TransactionTemplate 締め = new TransactionTemplate(
                new DataSourceTransactionManager(Objects.requireNonNull(jdbc.getDataSource())));
        try (ExecutorService 実行 = Executors.newSingleThreadExecutor()) {
            Future<?> 応答 = 締め.execute(状態 -> {
                jdbc.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = '締め申請中' WHERE \"月度\" = ?", 月度);
                Future<?> 途中 = 実行.submit(操作);
                assertThatThrownBy(() -> 途中.get(500, TimeUnit.MILLISECONDS)).isInstanceOf(TimeoutException.class);
                return 途中;
            });
            assertThatThrownBy(応答::get).hasCauseInstanceOf(断り方);
        }
    }
}
