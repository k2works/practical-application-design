package com.example.salesmanagement.ecorder.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.application.EC商品対応の登録;
import com.example.salesmanagement.ecorder.application.EC顧客の統合候補;
import com.example.salesmanagement.ecorder.application.EC注文の取込;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品名の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** S-24 顧客統合（US-37）。候補を見て、統合・新規登録・解除する。個人情報は伏せて見せ、見たことを監査に残す。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class EC顧客統合画面Test {

    private static final String 氏名 = "画面テスト 花子";
    private static final String メール = "ec-screen@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private EC顧客の統合候補 候補;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private 商品名の照会 商品名;

    private static String 新しい電話() {
        return "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
    }

    private EC注文番号 取込済の注文(String 電話) {
        String 商品 = "SKU-" + UUID.randomUUID();
        対応の登録.登録する(new EC商品コード(商品), new 商品コード("PD000001"));
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        取込.取り込む(番号, EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る(氏名, メール, 電話, true), List.of(EC注文明細.作る(商品, 1, 500))));
        return 番号;
    }

    private 顧客番号 顧客を登録する(String 電話) {
        return 顧客登録.登録する(new 顧客名("既存 太郎"), new 顧客識別(new 電話番号(電話), null)).顧客番号();
    }

    /** MockMvc の実行で認証の情報が消えるので、操作者を入れ直してから状態を足す。 */
    private void 出荷済にする(EC注文番号 番号) {
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
                org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                        "senmu", "n/a", List.of()));
        注文.状態を記録する(番号, EC注文の状態.出荷済);
    }

    private EC注文の状態 状態(EC注文番号 番号) {
        return 注文.探す(番号).orElseThrow().状態();
    }

    private java.util.Optional<顧客番号> 統合先(EC注文番号 番号) {
        return 候補.統合先(番号);
    }

    @Test
    void 一覧に_統合待ちの注文が出る() throws Exception {
        EC注文番号 番号 = 取込済の注文(新しい電話());

        mockMvc.perform(get("/ec-customers"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(番号.値())))
                .andExpect(content().string(Matchers.not(Matchers.containsString(氏名))));
    }

    @Test
    void 詳細に_候補が伏せた表示で出て_メールと電話の全桁は出ない_見たことが監査に残る() throws Exception {
        String 電話 = 新しい電話();
        顧客番号 既存 = 顧客を登録する(電話);
        EC注文番号 番号 = 取込済の注文(電話);

        mockMvc.perform(get("/ec-customers/" + 番号.値()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(既存.値())))
                .andExpect(content().string(Matchers.containsString("既存 太郎")))
                .andExpect(content().string(Matchers.containsString(氏名)))
                .andExpect(content().string(Matchers.containsString("-****-")))
                .andExpect(content().string(Matchers.not(Matchers.containsString(電話))))
                .andExpect(content().string(Matchers.not(Matchers.containsString(メール))));

        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"テーブル名\" = 'EC顧客データ' AND \"レコードID\" = ?"
                        + " AND \"操作\" = '閲覧'", Integer.class, 番号.値())).isEqualTo(1);
    }

    @Test
    void 候補の顧客に統合すると_統合先が決まり_解除で外れる_状態は取込済のまま() throws Exception {
        String 電話 = 新しい電話();
        顧客番号 既存 = 顧客を登録する(電話);
        EC注文番号 番号 = 取込済の注文(電話);

        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/match").with(csrf()).param("customer", 既存.値()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ec-customers/" + 番号.値() + "?done=matched"));
        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
        assertThat(統合先(番号)).contains(既存);
        mockMvc.perform(get("/ec-customers/" + 番号.値()).param("done", "matched"))
                .andExpect(content().string(Matchers.containsString("統合しました")))
                .andExpect(content().string(Matchers.containsString("統合を解除する")));

        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/unmatch").with(csrf()).param("reason", "取り違えたため"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ec-customers/" + 番号.値() + "?done=unmatched"));
        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
        assertThat(統合先(番号)).isEmpty();
    }

    @Test
    void 解除の画面には_理由の欄と_個人情報を書かない注意が出る_出荷後の案内は出荷済のときだけ() throws Exception {
        String 電話 = 新しい電話();
        顧客番号 既存 = 顧客を登録する(電話);
        EC注文番号 番号 = 取込済の注文(電話);
        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/match").with(csrf()).param("customer", 既存.値()));

        mockMvc.perform(get("/ec-customers/" + 番号.値()))
                .andExpect(content().string(Matchers.containsString("name=\"reason\"")))
                .andExpect(content().string(Matchers.containsString("個人情報は書かないでください")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("after-ship-note"))));

        出荷済にする(番号);
        mockMvc.perform(get("/ec-customers/" + 番号.値()))
                .andExpect(content().string(Matchers.containsString("after-ship-note")))
                .andExpect(content().string(Matchers.containsString("管理者だけが、理由を書いて")));
    }

    @Test
    void 出荷後に理由なしで解除すると_誤りを出し_統合先は残る() throws Exception {
        String 電話 = 新しい電話();
        顧客番号 既存 = 顧客を登録する(電話);
        EC注文番号 番号 = 取込済の注文(電話);
        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/match").with(csrf()).param("customer", 既存.値()));
        出荷済にする(番号);

        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/unmatch").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("出荷後の解除は")));
        assertThat(統合先(番号)).contains(既存);
    }

    @Test
    void 候補が無いときは_新規の顧客として登録できる() throws Exception {
        EC注文番号 番号 = 取込済の注文(新しい電話());

        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/new").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ec-customers/" + 番号.値() + "?done=created"));

        assertThat(統合先(番号)).isPresent();
    }

    @Test
    void 存在しない顧客番号で統合すると_誤りを出して_状態は変わらない() throws Exception {
        EC注文番号 番号 = 取込済の注文(新しい電話());

        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/match").with(csrf()).param("customer", "CST999999"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("顧客が見つかりません")));

        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 同じ電話の顧客がいるのに_新規で登録しようとすると_誤りを出す() throws Exception {
        String 電話 = 新しい電話();
        顧客を登録する(電話);
        EC注文番号 番号 = 取込済の注文(電話);

        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/new").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("同じ電話番号")));

        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 詳細に_注文の中身と候補の見分けが出て_伏せていない連絡先と配送先は出ない() throws Exception {
        String 電話 = 新しい電話();
        顧客番号 既存 = 顧客を登録する(電話);
        jdbc.update("UPDATE \"顧客マスタ\" SET \"顧客名カナ\" = 'きぞん たろう' WHERE \"取引先コード\" = ? AND \"顧客枝番\" = '00'",
                既存.値());
        EC注文番号 番号 = 取込済の注文(電話);

        mockMvc.perform(get("/ec-customers/" + 番号.値()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("注文の中身")))
                .andExpect(content().string(Matchers.containsString("合計")))
                .andExpect(content().string(Matchers.containsString("500")))
                .andExpect(content().string(Matchers.containsString("きぞん たろう")))
                .andExpect(content().string(Matchers.containsString(商品名.名称(new 商品コード("PD000001")).orElseThrow())))
                .andExpect(content().string(Matchers.containsString("最終来店日")))
                .andExpect(content().string(Matchers.containsString("来店なし")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("東京都"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("千代田区"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString(電話))))
                .andExpect(content().string(Matchers.not(Matchers.containsString(メール))));
    }

    @Test
    void 顧客番号の手入力は_相手を見せる確認を挟み_確定するまで統合されない() throws Exception {
        顧客番号 既存 = 顧客を登録する(新しい電話());
        EC注文番号 番号 = 取込済の注文(新しい電話());

        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/preview").with(csrf()).param("customer", 既存.値()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("統合する相手の確認")))
                .andExpect(content().string(Matchers.containsString("既存 太郎")))
                .andExpect(content().string(Matchers.containsString("最終来店日")))
                .andExpect(content().string(Matchers.containsString("この顧客に統合を確定する")));
        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);

        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/match").with(csrf()).param("customer", 既存.値()))
                .andExpect(status().is3xxRedirection());
        assertThat(統合先(番号)).contains(既存);
    }

    @Test
    void 見つからない顧客番号は_確認の前に断り_統合されない() throws Exception {
        EC注文番号 番号 = 取込済の注文(新しい電話());

        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/preview").with(csrf()).param("customer", "CST999999"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("顧客が見つかりません")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("統合する相手の確認"))));
        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 手入力の確認で見せた顧客の番号が_閲覧として監査に残り_氏名は書かれない() throws Exception {
        顧客番号 既存 = 顧客を登録する(新しい電話());
        EC注文番号 番号 = 取込済の注文(新しい電話());
        int 前 = 閲覧の件数(既存);

        mockMvc.perform(post("/ec-customers/" + 番号.値() + "/preview").with(csrf()).param("customer", 既存.値()))
                .andExpect(status().isOk());

        assertThat(閲覧の件数(既存)).isEqualTo(前 + 1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"レコードID\" = ?"
                + " AND \"備考\" LIKE '%既存 太郎%'", Integer.class, 既存.値())).isZero();
    }

    private int 閲覧の件数(顧客番号 顧客) {
        Integer 件数 = jdbc.queryForObject("SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"テーブル名\" = '顧客マスタ'"
                + " AND \"レコードID\" = ? AND \"操作\" = '閲覧'", Integer.class, 顧客.値());
        return Objects.requireNonNull(件数);
    }

    @Test
    void 対応表に無いEC商品は_コードだけが出て_対応なしと示す() throws Exception {
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        取込.取り込む(番号, EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る(氏名, メール, 新しい電話(), true), List.of(EC注文明細.作る("SKU-NOMAP-" + 番号.値(), 1, 500))));

        mockMvc.perform(get("/ec-customers/" + 番号.値()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("SKU-NOMAP-")))
                .andExpect(content().string(Matchers.containsString("（対応なし）")));
    }
}
