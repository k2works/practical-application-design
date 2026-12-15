package com.example.salesmanagement.customer.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.重複の候補がある;
import com.example.salesmanagement.customer.domain.顧客;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.電話番号;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** 顧客を登録する（US-07）。同じ電話番号の顧客がいれば、登録せずに候補を示す。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("staff")
class 顧客の登録Test {

    @Autowired
    private 顧客の登録 登録;

    @Autowired
    private 顧客リポジトリ 顧客一覧;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 登録すると顧客番号が採番され読み直せる() {
        String 電話 = 新しい電話番号();

        顧客 登録した = 登録.登録する(new 顧客名("登録 花子"), new 顧客識別(new 電話番号(電話), null));

        assertThat(登録した.顧客番号().値()).matches("CST\\d{6}");
        顧客 読み直し = 顧客一覧.顧客番号で探す(登録した.顧客番号()).orElseThrow();
        assertThat(読み直し.顧客名().値()).isEqualTo("登録 花子");
        assertThat(読み直し.識別().電話番号().値()).isEqualTo(電話);
        assertThat(読み直し.識別().会員番号()).isNull();
    }

    @Test
    void 会員番号だけでも登録できる() {
        String 会員 = "M-" + UUID.randomUUID().toString().substring(0, 8);

        顧客 登録した = 登録.登録する(new 顧客名("会員 次郎"), new 顧客識別(null, new 会員番号(会員)));

        assertThat(顧客一覧.顧客番号で探す(登録した.顧客番号()).orElseThrow().識別().会員番号().値()).isEqualTo(会員);
    }

    @Test
    void 同じ電話番号の顧客がいて会員番号がなければ登録せず候補を示す() {
        String 電話 = 新しい電話番号();
        顧客 既存 = 登録.登録する(new 顧客名("既存 一郎"), new 顧客識別(new 電話番号(電話), null));
        int 登録の前 = 顧客の件数();

        顧客名 名前 = new 顧客名("新規 二郎");
        顧客識別 識別 = new 顧客識別(new 電話番号(電話), null);

        assertThatThrownBy(() -> 登録.登録する(名前, 識別))
                .isInstanceOfSatisfying(重複の候補がある.class, 例外 -> {
                    assertThat(例外.候補().顧客番号の一覧()).containsExactly(既存.顧客番号().値());
                    assertThat(例外.getMessage()).contains("同一人物");
                });
        assertThat(顧客の件数()).isEqualTo(登録の前);
    }

    @Test
    void 電話番号のハイフンの有無が違っても同じ電話番号として候補にする() {
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\")"
                + " VALUES ('CTX001', '旧データ', CAST('顧客' AS \"取引先区分\"), 't', 't')");
        jdbc.update("INSERT INTO \"顧客マスタ\" (\"取引先コード\", \"顧客枝番\", \"顧客区分\", \"顧客名\", \"電話番号\","
                + " \"作成者\", \"更新者\") VALUES ('CTX001', '00', CAST('最終消費者' AS \"顧客区分\"), '旧データ',"
                + " '090-7770-0001', 't', 't')");

        顧客名 名前 = new 顧客名("新規");
        顧客識別 識別 = new 顧客識別(new 電話番号("09077700001"), null);

        assertThatThrownBy(() -> 登録.登録する(名前, 識別)).isInstanceOf(重複の候補がある.class);
    }

    @AfterEach
    void 旧データを消す() {
        jdbc.update("DELETE FROM \"顧客マスタ\" WHERE \"取引先コード\" = 'CTX001'");
        jdbc.update("DELETE FROM \"取引先マスタ\" WHERE \"取引先コード\" = 'CTX001'");
    }

    @Test
    void 別人なら新しい会員番号を識別キーにして登録を続けられる() {
        String 電話 = 新しい電話番号();
        登録.登録する(new 顧客名("既存 一郎"), new 顧客識別(new 電話番号(電話), null));
        String 会員 = "M-" + UUID.randomUUID().toString().substring(0, 8);

        顧客 別人 = 登録.登録する(new 顧客名("別人 三郎"), new 顧客識別(new 電話番号(電話), new 会員番号(会員)));

        assertThat(顧客一覧.顧客番号で探す(別人.顧客番号())).isPresent();
        assertThat(顧客一覧.同じ識別の顧客を探す(new 顧客識別(new 電話番号(電話), null)).顧客番号の一覧()).hasSize(2);
    }

    @Test
    void 会員番号が同じなら必ず登録せず候補を示す() {
        String 会員 = "M-" + UUID.randomUUID().toString().substring(0, 8);
        登録.登録する(new 顧客名("既存 一郎"), new 顧客識別(null, new 会員番号(会員)));

        顧客名 名前 = new 顧客名("新規 二郎");
        顧客識別 識別 = new 顧客識別(new 電話番号(新しい電話番号()), new 会員番号(会員));

        assertThatThrownBy(() -> 登録.登録する(名前, 識別)).isInstanceOf(重複の候補がある.class);
    }

    @Test
    void 登録は監査ログに残り氏名と電話番号は書かない() {
        String 電話 = 新しい電話番号();

        顧客 登録した = 登録.登録する(new 顧客名("監査 太郎"), new 顧客識別(new 電話番号(電話), null));

        String 備考 = jdbc.queryForObject(
                "SELECT COALESCE(\"備考\", '') FROM \"監査ログデータ\" WHERE \"レコードID\" = ?"
                        + " AND \"テーブル名\" = '顧客マスタ' AND CAST(\"操作\" AS VARCHAR) = '登録'",
                String.class, 登録した.顧客番号().値());
        assertThat(備考).doesNotContain("監査 太郎").doesNotContain(電話);
    }

    private int 顧客の件数() {
        Integer 件数 = jdbc.queryForObject("SELECT count(*) FROM \"顧客マスタ\"", Integer.class);
        return 件数 == null ? 0 : 件数;
    }

    private static String 新しい電話番号() {
        return "090" + String.format("%08d", Math.abs(UUID.randomUUID().getLeastSignificantBits()) % 100_000_000L);
    }
}
