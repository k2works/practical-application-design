package com.example.accounting.statement.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.監査の読み取り;
import com.example.accounting.testsupport.記録の初期化;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 財務諸表と科目別の残高の CSV 出力（US-22）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 財務諸表のCSV出力Test {

    private static final 操作者 経理 = new 操作者("keiri");

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    @Autowired
    private 下書きの保存 保存;

    @Autowired
    private 仕訳の確定 確定;

    @BeforeEach
    void 四月と五月の売上を確定する() {
        準備.用意する();
        確定する("2027-04-10", 100_000);
        確定する("2027-05-10", 23_000);
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 科目別の残高は_年度の初めからの合計と残高を出す() throws Exception {
        String 本文 = 本文("/account-balances.csv?to=2027-05-31&confirmed=true");

        assertThat(本文).startsWith("\uFEFF決算期,開始日,終了日,勘定科目コード,勘定科目名,借方合計,貸方合計,残高\r\n")
                .contains("2027,2027-04-01,2027-05-31,11410,売掛金,135300,0,135300\r\n",
                        "2027,2027-04-01,2027-05-31,41110,", ",0,123000,123000\r\n");
    }

    @Test
    void 科目別の残高は_同じ期間の合計残高試算表と一致する() throws Exception {
        String 残高 = 本文("/account-balances.csv?to=2027-05-31&confirmed=true");
        String 試算表 = 本文("/trial-balance.csv?from=2027-04-01&to=2027-05-31");

        assertThat(残高.lines().skip(1).map(行 -> 列(行, 3, 5, 6, 7)))
                .containsExactlyElementsOf(試算表.lines().skip(1).filter(行 -> !行.startsWith("合計"))
                        .map(行 -> 列(行, 0, 4, 5, 6)).toList());
    }

    @Test
    void 財務諸表は_画面の表と集計の指定のまま出す() throws Exception {
        assertThat(本文("/financial-statements.csv?to=2027-05-31&confirmed=true"))
                .startsWith("\uFEFF帳票,終了日,項目,勘定科目コード,金額\r\n")
                .contains("貸借対照表,2027-05-31,売掛金,11410,135300\r\n",
                        "貸借対照表,2027-05-31,資産の合計,,135300\r\n",
                        "貸借対照表,2027-05-31,負債・純資産の合計,,135300\r\n");
        assertThat(本文("/financial-statements.csv?to=2027-05-31&view=損益計算書&confirmed=true"))
                .contains("損益計算書,2027-05-31,当期純利益,,23000\r\n");
        assertThat(本文("/financial-statements.csv?to=2027-05-31&view=損益計算書&span=累計&confirmed=true"))
                .contains("損益計算書,2027-05-31,当期純利益,,123000\r\n");
    }

    @Test
    void 締めていない期間は_未確定の確認がなければ出さず_監査にも残さない() throws Exception {
        for (String 表 : new String[] {"/financial-statements.csv", "/account-balances.csv"}) {
            String 住所 = 表 + "?to=2027-05-31";
            開く(住所).andExpect(status().isUnprocessableContent())
                    .andExpect(content().string(containsString("未確定の数字であることを確認してから出力してください。")));
        }

        assertThat(監査の読み取り.すべて(jdbcTemplate)).noneMatch(行 -> 行.contains("/出力/"));
    }

    @Test
    void ファイル名は_締めていなければ暫定と示し_締めていれば示さない() throws Exception {
        assertThat(ファイル名("/account-balances.csv?to=2027-05-31&confirmed=true"))
                .contains("科目別残高_2027-04-01_2027-05-31_暫定.csv");
        assertThat(ファイル名("/financial-statements.csv?to=2027-05-31&confirmed=true"))
                .contains("貸借対照表_2027-05-31_暫定.csv");

        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('締め済' AS \"会計期間状態\") "
                + "WHERE \"決算期\" = 2027 AND \"月度\" = 1");

        assertThat(ファイル名("/financial-statements.csv?to=2027-04-30")).contains("貸借対照表_2027-04-30.csv");
    }

    @Test
    void 出力を監査に残す() throws Exception {
        本文("/account-balances.csv?to=2027-05-31&confirmed=true");
        本文("/financial-statements.csv?to=2027-05-31&view=損益計算書&span=累計&confirmed=true");

        assertThat(監査の読み取り.すべて(jdbcTemplate)).contains(
                "keiri/出力/成功/科目別残高CSV/2027-05-31",
                "keiri/出力/成功/損益計算書CSV/2027-05-31 累計");
    }

    @Test
    void 一覧にない月は断る() throws Exception {
        開く("/account-balances.csv?to=2031-01-31&confirmed=true").andExpect(status().isUnprocessableContent());
        開く("/financial-statements.csv?to=abc&confirmed=true").andExpect(status().isUnprocessableContent());
    }

    @Test
    void 画面には_締めていない月だけ確認の欄を示す() throws Exception {
        開く("/financial-statements?to=2027-05-31")
                .andExpect(content().string(containsString("未確定の数字であることを確認しました")));

        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('締め済' AS \"会計期間状態\") "
                + "WHERE \"決算期\" = 2027 AND \"月度\" = 1");

        開く("/financial-statements?to=2027-04-30").andExpect(content().string(
                org.hamcrest.Matchers.not(containsString("未確定の数字であることを確認しました"))));
    }

    private static String 列(String 行, int... 位置) {
        String[] 欄 = 行.split(",");
        return java.util.Arrays.stream(位置).mapToObj(番号 -> 欄[番号]).collect(java.util.stream.Collectors.joining(","));
    }

    private String 本文(String 住所) throws Exception {
        return 開く(住所).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
    }

    private String ファイル名(String 住所) throws Exception {
        return org.springframework.http.ContentDisposition.parse(java.util.Objects.requireNonNull(
                開く(住所).andReturn().getResponse().getHeader("Content-Disposition"))).getFilename();
    }

    private ResultActions 開く(String 住所) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(住所).with(user("keiri")));
    }

    private void 確定する(String 日付, long 税抜) {
        var 番号 = 保存.保存する(new 保存要求ID(UUID.randomUUID().toString()), 仕訳の例.税込の売上(日付, 税抜), 経理)
                .下書き().番号();
        確定.確定する(番号, 1, new 確定要求ID(UUID.randomUUID().toString()), 経理);
    }
}
