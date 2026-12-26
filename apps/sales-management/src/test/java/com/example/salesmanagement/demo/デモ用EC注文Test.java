package com.example.salesmanagement.demo;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.ecorder.application.EC顧客の統合候補;
import com.example.salesmanagement.ecorder.application.デモのEC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** デモ環境（demo プロファイル）に、EC 商品の対応と、保留・統合待ちの EC 注文が入っている。 */
@SpringBootTest
@ActiveProfiles("demo")
class デモ用EC注文Test {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private EC顧客の統合候補 候補;

    @Autowired
    private デモのEC注文 デモ;

    private int 件数(String sql) {
        return Objects.requireNonNull(jdbc.queryForObject(sql, Integer.class));
    }

    private long 状態の件数(EC注文の状態 状態) {
        return 注文.要約の一覧().絞る(状態).要約().count();
    }

    @Test
    void EC商品の対応が入っている() {
        assertThat(件数("SELECT COUNT(DISTINCT \"EC商品コード\") FROM \"EC商品対応データ\"")).isGreaterThanOrEqualTo(3);
    }

    @Test
    void 保留と統合待ちの注文が入っている() {
        assertThat(状態の件数(EC注文の状態.保留)).isGreaterThanOrEqualTo(1);
        assertThat(状態の件数(EC注文の状態.取込済)).isGreaterThanOrEqualTo(1);
    }

    @Test
    void 統合待ちの注文には_電話の一致する候補が出る() {
        var 待ち = 注文.要約の一覧().絞る(EC注文の状態.取込済).要約().findFirst().orElseThrow();

        assertThat(候補.探す(待ち.番号()).候補().count()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void 二度実行しても_件数は変わらない() {
        int 前 = 件数("SELECT COUNT(*) FROM \"EC注文データ\"");

        デモ.入れる();

        assertThat(件数("SELECT COUNT(*) FROM \"EC注文データ\"")).isEqualTo(前);
    }
}
