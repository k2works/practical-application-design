package com.example.accounting.statement.presentation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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
import com.example.accounting.testsupport.記録の初期化;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 財務諸表の画面（S-08、US-19）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 財務諸表画面Test {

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

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 選んだ月の末日までの貸借対照表を_締め前の数字として示す() throws Exception {
        準備.用意する();
        確定する("2027-04-10", 100_000);
        確定する("2027-05-10", 23_000);

        開く("/financial-statements?to=2027-05-31").andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("2027 年 5 月 31 日現在"), containsString("暫定（締め前）"),
                        containsString("流動資産"), containsString("135,300"), containsString("当期の利益"),
                        containsString("123,000"), containsString("一致しています"),
                        containsString(">財務諸表</a>"))));
        開く("/financial-statements?to=2027-04-30")
                .andExpect(content().string(allOf(containsString("110,000"), not(containsString("135,300")))));
    }

    @Test
    void 月を指定しなければ_締めていない最初の月を示す() throws Exception {
        準備.用意する();
        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('締め済' AS \"会計期間状態\") "
                + "WHERE \"決算期\" = 2027 AND \"月度\" = 1");

        開く("/financial-statements").andExpect(content().string(containsString("2027 年 5 月 31 日現在")));
    }

    /** 社長が承認の前に開くと、承認する月が出る。 */
    @Test
    void 締め申請中の月は締めていないので_月を指定しなければ示す() throws Exception {
        準備.用意する();
        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('締め申請中' AS \"会計期間状態\") "
                + "WHERE \"決算期\" = 2027 AND \"月度\" = 1");

        開く("/financial-statements").andExpect(content().string(containsString("2027 年 4 月 30 日現在")));
    }

    @Test
    void 科目から_期首からの総勘定元帳を開ける() throws Exception {
        準備.用意する();
        確定する("2027-05-10", 23_000);

        開く("/financial-statements?to=2027-05-31").andExpect(content().string(containsString(
                "<a href=\"/ledger?account=11410&amp;from=2027-04-01&amp;to=2027-05-31\">売掛金</a>")));
    }

    @Test
    void 損益計算書は_当月と累計を切り替えられる() throws Exception {
        準備.用意する();
        確定する("2027-04-10", 100_000);
        確定する("2027-05-10", 23_000);

        開く("/financial-statements?to=2027-05-31&view=損益計算書").andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("2027 年 5 月 1 日から 2027 年 5 月 31 日まで"), containsString("暫定（締め前）"),
                        containsString("売上総利益"), containsString("当期純利益"), containsString("23,000"),
                        not(containsString("123,000")),
                        containsString("from=2027-05-01&amp;to=2027-05-31"))));
        開く("/financial-statements?to=2027-05-31&view=損益計算書&span=累計")
                .andExpect(content().string(allOf(
                        containsString("2027 年 4 月 1 日から 2027 年 5 月 31 日まで"), containsString("123,000"),
                        containsString("from=2027-04-01&amp;to=2027-05-31"))));
    }

    @Test
    void 締めた月は_暫定と示さない() throws Exception {
        準備.用意する();
        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('締め済' AS \"会計期間状態\") "
                + "WHERE \"月度\" = 1");

        開く("/financial-statements?to=2027-04-30").andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("2027 年 4 月 30 日現在"), not(containsString("暫定（締め前）")))));
    }

    @Test
    void 印刷用に_会社名と単位と印刷のボタンを持つ() throws Exception {
        準備.用意する();

        画面の呼び出し.用意する(context).perform(get("/financial-statements").with(user("keiri")))
                .andExpect(content().string(allOf(
                        containsString("class=\"print-only\">D 社　単位：円</p>"),
                        containsString("印刷する（PDF で保存）"),
                        containsString("/statement/print.js"))));
    }

    @Test
    void 会計期間にない月の印刷は_記録しない() throws Exception {
        準備.用意する();

        画面の呼び出し.用意する(context).perform(post("/financial-statements/print")
                        .param("to", "1999-04-15").with(user("keiri")).with(csrf()))
                .andExpect(status().isUnprocessableContent());

        assertThat(jdbcTemplate.queryForList("SELECT 1 FROM \"監査ログデータ\" WHERE CAST(\"操作\" AS VARCHAR) = '出力'"))
                .isEmpty();
    }

    @Test
    void 印刷すると_何を印刷したかを監査ログに残す() throws Exception {
        準備.用意する();

        画面の呼び出し.用意する(context).perform(post("/financial-statements/print")
                        .param("to", "2027-04-30").param("view", "損益計算書").param("span", "累計")
                        .with(user("keiri")).with(csrf()))
                .andExpect(status().isNoContent());

        assertThat(jdbcTemplate.queryForList("SELECT \"対象テーブル\" || ' ' || \"対象キー\" FROM \"監査ログデータ\" "
                + "WHERE CAST(\"操作\" AS VARCHAR) = '出力'", String.class))
                .containsExactly("損益計算書 2027-04-30 累計");
    }

    @Test
    void マイナスは_三角で示す() throws Exception {
        準備.用意する();
        確定.確定する(下書き(仕訳の例.仕訳("2027-04-11", 仕訳の例.行(1, com.example.accounting.master.domain.貸借区分.借方,
                "41110", 500, "10"), 仕訳の例.行(2, com.example.accounting.master.domain.貸借区分.貸方, "11410", 500, "99"))),
                1, new 確定要求ID(UUID.randomUUID().toString()), 経理);

        開く("/financial-statements?to=2027-04-30").andExpect(content().string(containsString("△500")));
    }

    @Test
    void 一覧にない月は_理由を示して断り_会計年度がなければ案内する() throws Exception {
        開く("/financial-statements").andExpect(status().isOk())
                .andExpect(content().string(containsString("会計年度がありません。")));

        準備.用意する();
        開く("/financial-statements?to=2027-04-15").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("期間は、一覧の月から選んでください。")));
    }

    private void 確定する(String 日付, long 税抜) {
        確定.確定する(下書き(仕訳の例.税込の売上(日付, 税抜)), 1, new 確定要求ID(UUID.randomUUID().toString()), 経理);
    }

    private com.example.accounting.journal.domain.仕訳ID 下書き(com.example.accounting.journal.domain.仕訳の内容 内容) {
        return 保存.保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, 経理).下書き().番号();
    }

    @Test
    void 前月を選ぶと_前月の金額と増減額と増減率を並べる() throws Exception {
        準備.用意する();
        確定する("2027-04-10", 100_000);
        確定する("2027-05-10", 23_000);

        開く("/financial-statements?to=2027-05-31&compare=前月").andExpect(content().string(allOf(
                containsString("前月（2027 年 4 月）"), containsString("増減額"), containsString("110,000"),
                containsString("135,300"), containsString("+25,300"), containsString("+23.00 %"))));
    }

    /** 0 と区別できるように、空欄にしない。 */
    @Test
    void 比較の対象の月がなければ_なしと示す() throws Exception {
        準備.用意する();
        確定する("2027-04-10", 100_000);

        開く("/financial-statements?to=2027-04-30&compare=前月&compare=前年同月&compare=前年度")
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(containsString("110,000"), containsString(">なし</td>"),
                        not(containsString("%</td>")))));
    }

    /** 当月にない科目も、比較の対象にあれば行に示す。 */
    @Test
    void 損益計算書は_前月だけにある科目も並べる() throws Exception {
        準備.用意する();
        確定する("2027-04-10", 100_000);

        開く("/financial-statements?to=2027-05-31&view=損益計算書&compare=前月").andExpect(content().string(allOf(
                containsString("前月（2027 年 4 月）"), containsString("100,000"), containsString("△100,000"),
                containsString("△100.00 %"))));
    }

    @Test
    void 月次の損益計算書では_前年度と比べず_累計を案内する() throws Exception {
        準備.用意する();
        確定する("2027-04-10", 100_000);

        開く("/financial-statements?to=2027-04-30&view=損益計算書&compare=前年度").andExpect(content().string(allOf(
                containsString("前年度との比較は、集計を累計にしてください。"), not(containsString("増減額")))));
    }

    private ResultActions 開く(String 住所) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(住所).with(user("keiri")));
    }
}
