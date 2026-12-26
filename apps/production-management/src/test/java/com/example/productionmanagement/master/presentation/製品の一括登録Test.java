package com.example.productionmanagement.master.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 製品を CSV で一括登録する（US-05）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "planner", roles = "生産管理課")
class 製品の一括登録Test {

    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void 所定の列のCSVを_まとめて登録し_件数を示す() throws Exception {
        登録する(目印 + " 鍋A,プレス加工製品,アルミニウム,\n" + 目印 + " 鍋B,プレス加工製品,ステンレス,高")
                .andExpect(status().is3xxRedirection())
                .andExpect(結果 -> assertThat(new HashMap<Object, Object>(結果.getFlashMap()))
                        .containsEntry("message", "製品を 2 件登録しました。"));

        assertThat(件数()).isEqualTo(2);
        mvc.perform(get("/masters/products/import")).andExpect(status().isOk());
    }

    @Test
    void 誤りが1行でもあれば_行番号と理由を示して_何も登録しない() throws Exception {
        String 内容 = """
                M 鍋A,プレス加工製品,アルミニウム,
                ,プレス加工製品,鉄,
                M 鍋B,なし,鉄,
                M 鍋A,プレス加工製品,鉄,
                列が足りない""".replace("M", 目印);

        String 本文 = 登録する(内容).andExpect(status().isUnprocessableContent())
                .andReturn().getResponse().getContentAsString();

        assertThat(本文).contains("製品名を入力してください", "製品区分を選んでください", "同じ名前の製品", "列は、");
        assertThat(件数()).isZero();
    }

    @Test
    void 見出しがないか_ファイルがなければ_断る() throws Exception {
        mvc.perform(multipart("/masters/products/import").with(csrf())).andExpect(status().isUnprocessableContent());
        mvc.perform(multipart("/masters/products/import").file(ファイル("x\ny")).with(csrf()))
                .andExpect(status().isUnprocessableContent());
    }

    private int 件数() {
        return jdbcTemplate.queryForList("SELECT 1 FROM \"品目マスタ\" WHERE \"品名\" LIKE ?", 目印 + "%").size();
    }

    private ResultActions 登録する(String 明細) throws Exception {
        return mvc.perform(multipart("/masters/products/import")
                .file(ファイル("製品名,製品区分,材質,価格帯\n" + 明細)).with(csrf()));
    }

    private static MockMultipartFile ファイル(String 内容) {
        return new MockMultipartFile("file", "products.csv", "text/csv", 内容.getBytes(Charset.forName("windows-31j")));
    }
}
