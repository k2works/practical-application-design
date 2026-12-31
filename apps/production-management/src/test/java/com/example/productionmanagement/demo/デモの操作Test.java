package com.example.productionmanagement.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.planning.application.ロットの作成;
import com.example.productionmanagement.planning.application.受注残の照会;
import com.example.productionmanagement.planning.application.生産計画の照会;
import com.example.productionmanagement.planning.application.計画の確定;
import com.example.productionmanagement.planning.domain.不足分;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.計画の版;
import com.example.productionmanagement.production.application.完了の受け付け方;
import com.example.productionmanagement.production.application.完了の登録;
import com.example.productionmanagement.production.application.生産指示の照会;
import com.example.productionmanagement.production.domain.加工数;
import com.example.productionmanagement.production.domain.完了の内容;
import com.example.productionmanagement.production.domain.工程の進み;
import com.example.productionmanagement.production.domain.段取時間;
import com.example.productionmanagement.quality.application.検査の照会;
import com.example.productionmanagement.quality.application.検査の登録;
import com.example.productionmanagement.quality.domain.検査の内容;
import com.example.productionmanagement.quality.domain.検査数;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.shipping.application.出荷の指示;
import com.example.productionmanagement.shipping.application.出荷の照会;
import com.example.productionmanagement.shipping.application.出荷待ちの照会;
import com.example.productionmanagement.shipping.application.納品の登録;
import com.example.productionmanagement.shipping.domain.指示の内容;
import com.example.productionmanagement.shipping.domain.納品実績;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** デモの業務データから、どの業務の操作も続けられることを、アプリケーションを通して確かめる。 */
@SpringBootTest(properties = {"prodmgmt.login.prefill=true", "spring.config.import=classpath:demo-users.yaml"})
@AutoConfigureMockMvc
@Transactional
class デモの操作Test {

    private static final String 板金加工製品 = "PROD-0008";

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.デモの設定("demo_operations").forEach((名前, 値) -> registry.add(名前, () -> 値));
    }

    @Tag("US-13-AC1")
    @ParameterizedTest
    @ValueSource(strings = {
        "sales", "planner", "factory", "inspector", "president", "press-terminal", "inspection-terminal",
        "material", "design", "diemaking"})
    void ログインの画面に載せた利用者は_同じパスワードで入れて_変えられない(String ログインID) throws Exception {
        mvc.perform(get("/login")).andExpect(content().string(containsString("<code>" + ログインID + "</code>")));
        mvc.perform(formLogin().user(ログインID).password(ProductionDatabase.ADMIN_PASSWORD))
                .andExpect(authenticated().withUsername(ログインID));
        mvc.perform(post("/users/{id}/stop", ログインID).with(user("admin").roles("管理者")).with(csrf()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("変えられません")));
    }

    @Test
    @WithMockUser(username = "admin")
    void 不足している受注から_続きの番号でロットを作れる(@Autowired 受注残の照会 照会, @Autowired ロットの作成 作成) {
        assertThat(不足数(照会)).containsExactlyInAnyOrder(280L, 90L, 450L, 80L, 50L, 4L);

        照会.受注残().計画していない明細().値().stream()
                .filter(明細 -> !板金加工製品.equals(明細.製品コード().値()))
                .forEach(明細 -> assertThat(作成.作る(明細.番号())).isNotNull());

        assertThat(不足数(照会)).as("板金加工製品は、ロットを作らない").containsExactly(4L);
    }

    @Test
    @WithMockUser(username = "admin")
    void 来週の計画を_次の版として確定できる(@Autowired 生産計画の照会 照会, @Autowired 計画の確定 確定) {
        対象週 来週 = new 対象週(照会.今週().開始日().plusWeeks(1));
        int 前の版 = 照会.版(来週).最新().map(版 -> 版.番号().番号()).orElse(0);

        計画の版 版 = 確定.確定する(来週, true);

        assertThat(版.番号().番号()).isEqualTo(前の版 + 1);
        assertThat(照会.週のロット(来週).計画中().空()).isTrue();
        assertThat(照会.予定のないロット().値()).hasSize(1);
    }

    @Test
    @WithMockUser(username = "admin")
    void 今日の生産指示に_完了を登録できる(@Autowired 生産指示の照会 照会, @Autowired 完了の登録 登録) {
        assertThat(照会.日の指示(照会.今日()).値()).hasSize(4).allSatisfy(指示 -> {
            assertThat(指示.進み()).isEqualTo(工程の進み.着手できる);
            段取時間 段取 = Optional.of(new 段取時間(40)).filter(_ -> 指示.工程().金型を使う()).orElse(null);
            assertThat(登録.完了する(指示.ロット(), 指示.工順(), new 完了の内容(
                    new 加工数(指示.予定数()), 段取, new 担当者コード("WK-001"), 要求()), new 完了の受け付け方(false, null))).isNotNull();
        });
    }

    @Test
    @WithMockUser(username = "admin")
    void 検査を待つロットを_合格にできる(@Autowired 検査の照会 照会, @Autowired 検査の登録 登録) {
        assertThat(照会.検査待ちのロット()).hasSize(2).allSatisfy(待ち -> assertThat(登録.登録する(待ち.ロット(),
                new 検査の内容(new 検査数(待ち.数量(), 0), new 担当者コード("WK-004"), 要求()))).isNotNull());
    }

    @Test
    @WithMockUser(username = "admin")
    void 引当済の受注に出荷を指示し_納品できる(
            @Autowired 出荷待ちの照会 待ち, @Autowired 出荷の指示 指示, @Autowired 出荷の照会 照会, @Autowired 納品の登録 納品) {
        assertThat(待ち.一覧().値()).hasSize(2).allSatisfy(受注 -> assertThat(
                指示.指示する(List.of(受注.受注明細()), new 指示の内容(待ち.今日(), true, 要求()))).isNotNull());

        assertThat(照会.納品待ち().値()).hasSize(3).allSatisfy(出荷 -> assertThat(
                納品.登録する(出荷.番号(), new 納品実績(照会.今日(), 照会.今日(), 要求()))).isNotNull());
        assertThat(照会.納品待ち().値()).isEmpty();
    }

    @Test
    void 架空の顧客の続きの番号で_顧客を登録できる() throws Exception {
        mvc.perform(post("/masters/customers").with(user("sales").roles("営業")).with(csrf())
                        .param("name", "卸売 D 社").param("category", "卸売企業").param("orderMethod", "月次依頼")
                        .param("deliveryTerm", "納品指定日").param("destinationName", "倉庫"))
                .andExpect(redirectedUrl("/masters/customers"));

        mvc.perform(get("/masters/customers").with(user("sales").roles("営業")))
                .andExpect(content().string(containsString("CUS-004")));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "/materials", "/materials/structures", "/materials/requirements", "/materials/orders", "/materials/stocks",
        "/demand/forecasts", "/demand/plans", "/demand/capacity", "/die-cases", "/defects", "/exports",
        "/skills", "/ojt"})
    void 追加した業務の画面は_デモのデータを表示する(String 場所) throws Exception {
        mvc.perform(get(場所).with(user("admin").roles(
                        "資材課", "生産管理課", "設計課", "金型製作課", "品質管理課", "社長", "営業", "製造課")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("まだありません"))));
    }

    private static List<Long> 不足数(受注残の照会 照会) {
        return 照会.不足分(照会.受注残()).値().stream().map(不足分::不足数).filter(数 -> 数 > 0).toList();
    }

    private static 確定要求ID 要求() {
        return new 確定要求ID(UUID.randomUUID());
    }
}
