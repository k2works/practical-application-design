package com.example.salesmanagement.customer.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.customer.domain.顧客;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** 顧客の案内の希望（可・不可）を変える（US-10）。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("staff")
class 案内可否の変更Test {

    @Autowired
    private 顧客の登録 登録;

    @Autowired
    private 案内可否の変更 変更;

    @Autowired
    private 顧客リポジトリ 顧客一覧;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 登録で選ばなければ不可になる() {
        顧客 登録した = 登録.登録する(new 顧客名("既定 花子"), 識別());

        assertThat(登録した.案内()).isEqualTo(案内可否.不可);
        assertThat(読み直す(登録した).案内()).isEqualTo(案内可否.不可);
    }

    @Test
    void 登録で可を選ぶと保存される() {
        顧客 登録した = 登録.登録する(new 顧客名("可 花子"), 識別(), 案内可否.可);

        assertThat(読み直す(登録した).案内()).isEqualTo(案内可否.可);
    }

    @Test
    void 変えると保存され監査に氏名なしで残る() {
        顧客 登録した = 登録.登録する(new 顧客名("変更 太郎"), 識別());
        String 番号 = 登録した.顧客番号().値();

        変更.変える(new 顧客番号(番号), 案内可否.可);

        assertThat(読み直す(登録した).案内()).isEqualTo(案内可否.可);
        String 備考 = jdbc.queryForObject(
                "SELECT COALESCE(\"備考\", '') FROM \"監査ログデータ\" WHERE \"レコードID\" = ?"
                        + " AND \"テーブル名\" = '顧客マスタ' AND CAST(\"操作\" AS VARCHAR) = '更新'",
                String.class, 番号);
        assertThat(備考).isEqualTo("案内可否を変更").doesNotContain("変更 太郎");
    }

    @Test
    void 存在しない顧客は変えられない() {
        顧客番号 無い番号 = new 顧客番号("CST999999");

        assertThatThrownBy(() -> 変更.変える(無い番号, 案内可否.可))
                .isInstanceOf(業務ルール違反.class);
    }

    private 顧客 読み直す(顧客 登録した) {
        return 顧客一覧.顧客番号で探す(登録した.顧客番号()).orElseThrow();
    }

    private static 顧客識別 識別() {
        String 電話 = "090" + String.format("%08d", Math.abs(UUID.randomUUID().getLeastSignificantBits()) % 100_000_000L);
        return new 顧客識別(new 電話番号(電話), null);
    }
}
