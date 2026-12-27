package com.example.accounting.master.presentation;

import static org.hamcrest.Matchers.allOf;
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

import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import java.util.Objects;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 製品の変更と無効化の画面。 */
@SpringBootTest
@ActiveProfiles("dev")
class 製品の変更画面Test {

    private static final String 住所 = "/products/P-001";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mvc;

    @BeforeEach
    void 登録しておく() throws Exception {
        mvc = 画面の呼び出し.用意する(context);
        mvc.perform(post("/products").with(user("keiri")).with(csrf())
                        .param("code", "P-001").param("name", "W 製品")
                        .param("line", "").param("newLine", "基礎化粧品").param("tax", ""))
                .andExpect(redirectedUrl("/products"));
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 一覧のコードから開くと_今の値が入っている() throws Exception {
        開く("/products").andExpect(content().string(containsString("href=\"" + 住所 + "\"")));

        開く(住所).andExpect(content().string(allOf(
                containsString("value=\"W 製品\""), containsString("name=\"version\""))));
    }

    @Test
    void 変更すると一覧に戻る() throws Exception {
        変更する("新しい名称", 版()).andExpect(redirectedUrl("/products"));

        開く("/products").andExpect(content().string(containsString("<td>新しい名称</td>")));
    }

    @Test
    void 誤りは理由を示し_入力を残す() throws Exception {
        変更する("　", 版()).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("名称を入力してください。")));
    }

    @Test
    void 古い版の変更は競合として示す() throws Exception {
        int 版 = 版();
        変更する("先の変更", 版);

        変更する("後の変更", 版).andExpect(status().isConflict())
                .andExpect(content().string(allOf(
                        containsString("他の人が先に更新しました。"), containsString("value=\"先の変更\""))));
    }

    @Test
    void 確かめてから無効にし_無効にした製品は開けない() throws Exception {
        開く(住所 + "/deactivate?version=" + 版())
                .andExpect(content().string(containsString("無効にしますか？")));

        mvc.perform(post(住所 + "/deactivate").with(user("keiri")).with(csrf())
                        .param("version", String.valueOf(版())))
                .andExpect(redirectedUrl("/products"));

        開く("/products").andExpect(content().string(allOf(
                containsString("<td>無効</td>"), not(containsString("href=\"" + 住所 + "\"")))));
        mvc.perform(get(住所 + "/deactivate").param("version", "1").with(user("keiri")))
                .andExpect(redirectedUrl("/products"))
                .andExpect(flash().attribute("error", "無効にした製品は変えられません。"));
    }

    @Test
    void 無効にした製品は_確かめてから有効に戻せる() throws Exception {
        mvc.perform(post(住所 + "/deactivate").with(user("keiri")).with(csrf())
                .param("version", String.valueOf(版())));
        開く("/products").andExpect(content().string(containsString("href=\"" + 住所 + "/activate\"")));
        開く(住所 + "/activate").andExpect(content().string(containsString("有効に戻します。")));
        int 無効の版 = 版();

        mvc.perform(post(住所 + "/activate").with(user("keiri")).with(csrf())
                        .param("version", String.valueOf(無効の版)))
                .andExpect(redirectedUrl("/products"));

        開く(住所).andExpect(content().string(containsString("name=\"version\"")));
        mvc.perform(get(住所 + "/activate").with(user("keiri")))
                .andExpect(flash().attribute("error", "無効な製品ではありません。"));
    }

    private ResultActions 開く(String 先) throws Exception {
        return mvc.perform(get(先).with(user("keiri"))).andExpect(status().isOk());
    }

    private ResultActions 変更する(String 名称, int 版) throws Exception {
        return mvc.perform(post(住所).with(user("keiri")).with(csrf()).param("version", String.valueOf(版))
                .param("name", 名称).param("line", "F-01").param("newLine", "").param("tax", ""));
    }

    private int 版() {
        return Objects.requireNonNull(
                jdbcTemplate.queryForObject("SELECT \"バージョン\" FROM \"製品マスタ\"", Integer.class));
    }
}
