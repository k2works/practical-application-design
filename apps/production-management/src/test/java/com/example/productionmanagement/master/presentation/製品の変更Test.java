package com.example.productionmanagement.master.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.顧客の用意;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 製品の内容を変え、使わなくなった製品を無効にする（US-01、S-15）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = {"生産管理課", "営業"})
class 製品の変更Test {

    private static final String 一覧 = "/masters/products";

    /** DB は共有なので、テストごとに別の製品を使う。 */
    private final String 製品名 = "変更前 " + UUID.randomUUID();
    private String 場所;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 製品を登録しておく() throws Exception {
        mvc.perform(post(一覧).with(csrf()).with(user("admin").roles("生産管理課"))
                .param("name", 製品名).param("category", "プレス加工製品")
                .param("material", "アルミ").param("priceRange", "中"));
        場所 = 一覧 + "/" + 製品().get("品目コード");
    }

    @Test
    void 一覧から変更の画面へ移り_いまの内容が入っている() throws Exception {
        mvc.perform(get(一覧)).andExpect(content().string(containsString("href=\"" + 場所 + "/edit\"")));
        mvc.perform(get(場所 + "/edit"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"" + 製品名 + "\"")))
                .andExpect(content().string(containsString("value=\"アルミ\"")))
                .andExpect(content().string(containsString("プレス加工製品")));
    }

    @Test
    void 内容を変えると_一覧に出て_前の値が変更履歴に残る() throws Exception {
        String 新しい名前 = "変更後 " + UUID.randomUUID();

        変更する(新しい名前, "ステンレス", 1).andExpect(redirectedUrl(一覧)).andExpect(flash().attributeExists("message"));

        mvc.perform(get(一覧)).andExpect(content().string(containsString(新しい名前)))
                .andExpect(content().string(not(containsString(製品名))));
        assertThat(jdbcTemplate.queryForMap("SELECT * FROM \"品目マスタ\" WHERE \"品名\" = ?", 新しい名前))
                .containsEntry("材質", "ステンレス").containsEntry("価格帯", null)
                .containsEntry("更新者", "admin").containsEntry("バージョン", 2);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM \"変更履歴データ\" h WHERE CAST(h AS VARCHAR) LIKE ?", Integer.class,
                "%" + 製品名 + "%")).isEqualTo(1);
    }

    @Test
    void 製品区分は_送られても変わらない() throws Exception {
        mvc.perform(post(場所).with(csrf()).param("name", 製品名).param("material", "アルミ")
                .param("category", "板金加工製品").param("version", "1")).andExpect(redirectedUrl(一覧));

        assertThat(製品().get("製品区分")).hasToString("プレス加工製品");
    }

    @Test
    void 誤りがあると変わらず_理由が出て入力が残る() throws Exception {
        変更する(" ", "入力した材質", 1)
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("製品名を入力してください")))
                .andExpect(content().string(containsString("value=\"入力した材質\"")));

        assertThat(製品()).containsEntry("材質", "アルミ");
    }

    @Tag("US-01-AC5")
    @Test
    void ほかの人が先に変えていたら断り_いまの内容を示す() throws Exception {
        変更する(製品名, "先の人の材質", 1);

        変更する(製品名, "後の人の材質", 1)
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("ほかの人が先に変えました")))
                .andExpect(content().string(containsString("value=\"先の人の材質\"")));

        assertThat(製品()).containsEntry("材質", "先の人の材質");
    }

    @Test
    void 無効にすると_受注で選べず_一覧には残る() throws Exception {
        送る("/stop").andExpect(redirectedUrl(一覧));

        assertThat(製品().get("適用停止日")).isNotNull();
        mvc.perform(get("/orders/new").param("customer", 顧客コード()))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(製品名))));
        mvc.perform(get(一覧)).andExpect(content().string(containsString(製品名)));
        mvc.perform(get(場所 + "/edit")).andExpect(content().string(containsString("利用を再開する")));
    }

    @Tag("US-01-AC4")
    @Test
    void 画面を開いた後に無効になった製品では_受注できない() throws Exception {
        String コード = (String) 製品().get("品目コード");
        送る("/stop");

        mvc.perform(post("/orders").with(csrf()).param("customer", 顧客コード()).param("destination", "1")
                        .param("product", コード).param("quantity", "10")
                        .param("deliveryDate", LocalDate.now().plusMonths(1).toString()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("製品を選んでください")));

        assertThat(jdbcTemplate.queryForList("SELECT 1 FROM \"受注明細データ\" WHERE \"品目コード\" = ?", コード)).isEmpty();
    }

    @Test
    void 再開すると_また受注で選べる() throws Exception {
        送る("/stop");
        送る("/resume").andExpect(redirectedUrl(一覧));

        mvc.perform(get("/orders/new").param("customer", 顧客コード()))
                .andExpect(content().string(containsString(製品名)));
    }

    @Test
    void 二度無効にしても_初めの日と版は変わらない() throws Exception {
        送る("/stop");
        Map<String, Object> 一度目 = 製品();

        送る("/stop").andExpect(redirectedUrl(一覧));

        assertThat(製品()).isEqualTo(一度目);
    }

    @Test
    void ない製品は_見つからないと答える() throws Exception {
        mvc.perform(get(一覧 + "/PROD-NONE/edit")).andExpect(status().isNotFound());
        mvc.perform(post(一覧 + "/PROD-NONE/stop").with(csrf())).andExpect(status().isNotFound());
    }

    @Tag("US-01-AC2")
    @Test
    @WithMockUser(roles = "営業")
    void 参照だけの役割には_変更への入口を出さない() throws Exception {
        mvc.perform(get(一覧)).andExpect(content().string(not(containsString("/edit"))));
        送る("/stop").andExpect(status().isForbidden());
    }

    private ResultActions 変更する(String 名前, String 材質, int 版) throws Exception {
        return mvc.perform(post(場所).with(csrf()).param("name", 名前).param("material", 材質)
                .param("priceRange", "").param("version", String.valueOf(版)));
    }

    private ResultActions 送る(String 操作) throws Exception {
        return mvc.perform(post(場所 + 操作).with(csrf()));
    }

    private Map<String, Object> 製品() {
        return jdbcTemplate.queryForMap("SELECT * FROM \"品目マスタ\" WHERE \"品名\" = ?", 製品名);
    }

    private String 顧客コード() {
        String コード = "C-" + UUID.randomUUID().toString().substring(0, 8);
        顧客の用意.月次依頼の顧客(jdbcTemplate, コード, "顧客 " + コード, "倉庫 " + コード);
        return コード;
    }
}
