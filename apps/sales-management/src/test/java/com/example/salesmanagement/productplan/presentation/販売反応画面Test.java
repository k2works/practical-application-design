package com.example.salesmanagement.productplan.presentation;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.productplan.application.企画の商品登録;
import com.example.salesmanagement.productplan.application.商品企画の記録;
import com.example.salesmanagement.productplan.application.商品企画の照会;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.取扱の指定;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.課税の指定;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.time.LocalDateTime;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** S-22 販売反応（一覧、詳細、判断の記録）（US-29）。判断は PRG。誤りは、メッセージの全文で確かめる（T108）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 販売反応画面Test {

    private static final String 一覧 = "/sales-responses";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品企画の記録 企画記録;

    @Autowired
    private 企画の商品登録 商品登録;

    @Autowired
    private 商品企画の照会 照会;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 一覧には_商品にした企画だけが出る() throws Exception {
        String 名称 = "反応一覧-" + UUID.randomUUID();
        商品にした企画(名称);
        String 起こしただけ = "起こしただけ-" + UUID.randomUUID();
        企画記録.起こす(起こしただけ, "狙い", "店頭");

        mockMvc.perform(get(一覧))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(名称)))
                .andExpect(content().string(Matchers.not(Matchers.containsString(起こしただけ))));
    }

    @Test
    void 売れていない商品は_まだ売れていませんと出し_反応は0件() throws Exception {
        String 番号 = 商品にした企画("売れていない-" + UUID.randomUUID());

        mockMvc.perform(get(一覧 + "/" + 番号))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("まだ売れていません")))
                .andExpect(content().string(Matchers.containsString("提案への反応（0 件）")));
    }

    @Test
    void 売れ始めると_販路別と週次が出る() throws Exception {
        String 番号 = 商品にした企画("売れた-" + UUID.randomUUID());
        販売の仕込み.仕込む(jdbc, 照会.商品(番号).orElseThrow().値(), LocalDateTime.of(2030, 4, 1, 9, 0));

        mockMvc.perform(get(一覧 + "/" + 番号))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("直営小売")))
                .andExpect(content().string(Matchers.containsString("2030-04-01")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("まだ売れていません"))));
    }

    @Test
    void 期間の入力を出し_指定した期間の売上だけを見られる() throws Exception {
        String 番号 = 商品にした企画("期間の企画-" + UUID.randomUUID());
        String 商品 = 照会.商品(番号).orElseThrow().値();
        販売の仕込み.仕込む(jdbc, 商品, LocalDateTime.of(2030, 3, 20, 9, 0));
        販売の仕込み.仕込む(jdbc, 商品, LocalDateTime.of(2030, 4, 1, 9, 0));

        mockMvc.perform(get(一覧 + "/" + 番号))
                .andExpect(content().string(Matchers.containsString("name=\"from\"")))
                .andExpect(content().string(Matchers.containsString("name=\"to\"")))
                .andExpect(content().string(Matchers.containsString("2030-03-20 から 2030-04-01 まで")));
        mockMvc.perform(get(一覧 + "/" + 番号).param("from", "2030-03-25").param("to", "2030-03-31"))
                .andExpect(content().string(Matchers.containsString("2030-03-25 から 2030-03-31 まで")))
                .andExpect(content().string(Matchers.containsString("この期間は売れていません")))
                .andExpect(content().string(Matchers.containsString("value=\"2030-03-25\"")));
        mockMvc.perform(get(一覧 + "/" + 番号).param("from", "2030-03-31"))
                .andExpect(content().string(Matchers.containsString("2030-03-31 から 2030-04-01 まで")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("この期間は売れていません"))));
    }

    @Test
    void 期間の誤りは_メッセージの全文で断り_既定の期間を出す() throws Exception {
        String 番号 = 商品にした企画("期間の誤り-" + UUID.randomUUID());
        販売の仕込み.仕込む(jdbc, 照会.商品(番号).orElseThrow().値(), LocalDateTime.of(2030, 3, 20, 9, 0));

        mockMvc.perform(get(一覧 + "/" + 番号).param("from", "2030-04-01").param("to", "2030-03-01"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("期間の開始は、終了の日以前にしてください")))
                .andExpect(content().string(Matchers.containsString("2030-03-20 から 2030-04-01 まで")));
        mockMvc.perform(get(一覧 + "/" + 番号).param("from", "2029-03-31").param("to", "2030-04-01"))
                .andExpect(content().string(Matchers.containsString("期間は 366 日までにしてください")));
        mockMvc.perform(get(一覧 + "/" + 番号).param("from", "あした"))
                .andExpect(content().string(Matchers.containsString("日付は、yyyy-MM-dd の形（例 2030-04-01）で入力してください")));
    }

    @Test
    void 改良と判断したあとは_改良の企画を起こす導線が出る_継続に変えると消える() throws Exception {
        String 名称 = "改良の元-" + UUID.randomUUID();
        String 番号 = 商品にした企画(名称);
        mockMvc.perform(get(一覧 + "/" + 番号))
                .andExpect(content().string(Matchers.not(Matchers.containsString("改良の企画を起こす"))));

        mockMvc.perform(post(一覧 + "/" + 番号 + "/decision").with(csrf())
                .param("verdict", "改良").param("reason", "衣が厚いという声"));

        mockMvc.perform(get(一覧 + "/" + 番号))
                .andExpect(content().string(Matchers.containsString("改良の企画を起こす")))
                .andExpect(content().string(Matchers.containsString("href=\"/product-plans?improve=" + 番号 + "\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("aim="))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("name=" + 名称))));
        mockMvc.perform(get("/product-plans").param("improve", 番号))
                .andExpect(content().string(Matchers.containsString("value=\"" + 名称 + "（改良）\"")))
                .andExpect(content().string(Matchers.containsString("改良：衣が厚いという声</textarea>")));

        mockMvc.perform(post(一覧 + "/" + 番号 + "/decision").with(csrf())
                .param("verdict", "継続").param("reason", "改良して戻った"));
        mockMvc.perform(get(一覧 + "/" + 番号))
                .andExpect(content().string(Matchers.not(Matchers.containsString("改良の企画を起こす"))));
    }

    @Test
    void 判断を残すと_履歴に出る() throws Exception {
        String 番号 = 商品にした企画("判断する-" + UUID.randomUUID());

        mockMvc.perform(post(一覧 + "/" + 番号 + "/decision").with(csrf())
                        .param("verdict", "改良").param("reason", "衣が厚いという声が多い"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(一覧 + "/" + 番号));

        mockMvc.perform(get(一覧 + "/" + 番号))
                .andExpect(content().string(Matchers.containsString("改良")))
                .andExpect(content().string(Matchers.containsString("衣が厚いという声が多い")));
    }

    @Test
    void 理由がなければ_メッセージの全文で断り_入力を残す() throws Exception {
        String 番号 = 商品にした企画("誤り-" + UUID.randomUUID());

        mockMvc.perform(post(一覧 + "/" + 番号 + "/decision").with(csrf())
                        .param("verdict", "終了").param("reason", " "))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("理由を入力してください")));
    }

    @Test
    void 存在しない企画は_見つからないと出す() throws Exception {
        mockMvc.perform(get(一覧 + "/PLAN-0"))
                .andExpect(content().string(Matchers.containsString("商品にした企画 PLAN-0 がありません")));
    }

    @Test
    void 元の名称が長くても_改良の企画の名称は100文字に収まる() throws Exception {
        String 長い名称 = "長".repeat(97);
        String 番号 = 商品にした企画(長い名称);
        mockMvc.perform(post(一覧 + "/" + 番号 + "/decision").with(csrf())
                .param("verdict", "改良").param("reason", "見直す"));

        mockMvc.perform(get("/product-plans").param("improve", 番号))
                .andExpect(content().string(Matchers.containsString("value=\"" + "長".repeat(96) + "（改良）\"")));
    }

    @Test
    void 販売開始が366日より前なら_直近の366日を見ていると示す() throws Exception {
        String 番号 = 商品にした企画("長期-" + UUID.randomUUID());
        販売の仕込み.仕込む(jdbc, 照会.商品(番号).orElseThrow().値(), LocalDateTime.of(2028, 12, 1, 9, 0));
        販売の仕込み.仕込む(jdbc, 照会.商品(番号).orElseThrow().値(), LocalDateTime.of(2030, 4, 1, 9, 0));

        mockMvc.perform(get(一覧 + "/" + 番号))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("直近 366 日を表示しています")));
        mockMvc.perform(get(一覧 + "/" + 番号).param("from", "2028-12-01").param("to", "2029-11-30"))
                .andExpect(content().string(Matchers.not(Matchers.containsString("直近 366 日を表示しています"))));
    }

    @Test
    void 期間を指定したまま判断を記録すると_期間が保たれる() throws Exception {
        String 番号 = 商品にした企画("期間を保つ-" + UUID.randomUUID());
        販売の仕込み.仕込む(jdbc, 照会.商品(番号).orElseThrow().値(), LocalDateTime.of(2030, 3, 20, 9, 0));

        mockMvc.perform(get(一覧 + "/" + 番号).param("from", "2030-03-25").param("to", "2030-03-31"))
                .andExpect(content().string(Matchers.containsString(
                        "type=\"hidden\" name=\"from\" value=\"2030-03-25\"")));
        mockMvc.perform(post(一覧 + "/" + 番号 + "/decision").with(csrf())
                        .param("from", "2030-03-25").param("to", "2030-03-31")
                        .param("verdict", "継続").param("reason", "続ける"))
                .andExpect(redirectedUrl(一覧 + "/" + 番号 + "?from=2030-03-25&to=2030-03-31"));
        mockMvc.perform(post(一覧 + "/" + 番号 + "/decision").with(csrf())
                        .param("from", "2030-03-25").param("to", "2030-03-31")
                        .param("verdict", "終了").param("reason", " "))
                .andExpect(content().string(Matchers.containsString("理由を入力してください")))
                .andExpect(content().string(Matchers.containsString("2030-03-25 から 2030-03-31 まで")));
    }

    private String 商品にした企画(String 名称) {
        String 番号 = 企画記録.起こす(名称, "狙い", "店頭").番号().値();
        企画記録.試作を記録する(番号, "試作", 320);
        企画記録.採用する(番号, "原価が収まる");
        商品登録.登録する(番号, new 取扱の指定("加工品", 販売単位.個数売り, "冷蔵"),
                new 課税の指定(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て), new 金額(800));
        return 番号;
    }
}
