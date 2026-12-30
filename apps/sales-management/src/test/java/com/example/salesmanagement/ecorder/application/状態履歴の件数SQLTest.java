package com.example.salesmanagement.ecorder.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.testsupport.状態履歴の件数SQL;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 運用タスク（gulp db:history-count）の SQL を、H2（dev）で試す（G14）。本番の PostgreSQL では、PostgresEcStatusHistoryCountTest が確かめる。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 状態履歴の件数SQLTest {

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private PlatformTransactionManager 取引管理;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 状態履歴の件数を_注文ごとに数えた分布が返り_足した分だけ増える() {
        var 前 = 状態履歴の件数SQL.分布(jdbc);
        EC注文番号 三件 = 注文を足す(EC注文の状態.出荷指示済);
        EC注文番号 一件 = 注文を足す(EC注文の状態.取込済);

        assertThat(履歴の件数(三件)).isEqualTo(3L);
        assertThat(履歴の件数(一件)).isEqualTo(1L);
        var 後 = 状態履歴の件数SQL.分布(jdbc);
        // 共有の DB に他のテストの注文があっても崩れないよう、足す前との差で確かめる
        assertThat(後.getOrDefault(3, 0L) - 前.getOrDefault(3, 0L)).isEqualTo(1L);
        assertThat(後.getOrDefault(1, 0L) - 前.getOrDefault(1, 0L)).isEqualTo(1L);
        assertThat(合計(後) - 合計(前)).isEqualTo(2L);
        Long 注文の合計 = jdbc.queryForObject("SELECT count(DISTINCT \"EC注文ID\") FROM \"EC注文状態履歴データ\"", Long.class);
        assertThat(合計(後)).isEqualTo(注文の合計);
    }

    private static long 合計(java.util.Map<Integer, Long> 分布) {
        return 分布.values().stream().mapToLong(Long::longValue).sum();
    }

    private Long 履歴の件数(EC注文番号 番号) {
        return jdbc.queryForObject("""
                SELECT count(*) FROM "EC注文状態履歴データ" s
                JOIN "EC注文データ" o ON o."ID" = s."EC注文ID"
                WHERE o."EC注文番号" = ?""", Long.class, 番号.値());
    }

    /** 取込済で取り込み、指定の状態まで進める（取込済→引当済→出荷指示済）。 */
    private EC注文番号 注文を足す(EC注文の状態 最後の状態) {
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.of(2030, 4, 1, 10, 0), "東京都千代田区1-1",
                EC顧客.作る("山田 太郎", "taro@example.com", "09012345678", true),
                List.of(EC注文明細.作る("SKU-" + UUID.randomUUID(), 1, 500)));
        new TransactionTemplate(取引管理).executeWithoutResult(状態 -> {
            注文.取り込む(new EC注文(番号, 内容, EC注文の状態.取込済));
            if (最後の状態 == EC注文の状態.出荷指示済) {
                注文.状態を記録する(番号, EC注文の状態.引当済);
                注文.状態を記録する(番号, EC注文の状態.出荷指示済);
            }
        });
        return 番号;
    }}
