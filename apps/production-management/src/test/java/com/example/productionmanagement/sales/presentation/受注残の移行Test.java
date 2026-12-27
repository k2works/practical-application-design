package com.example.productionmanagement.sales.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.確定したロットの用意;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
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

/** 導入の時点の受注残を、元の受注日と納期のままで受注にする（運用設計 9.1）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "planner", roles = "生産管理課")
class 受注残の移行Test {

    private static final String 見出し = "顧客コード,納品先番号,製品コード,数量,受注日,納期\n";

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
    void 納期を過ぎた受注も元の日付で登録し_同じ受注は二度登録しない() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 3, 7));
        String 行 = 目印 + ",1," + 目印 + ",30,2020-01-06,2020-02-03\n";
        int 前の件数 = 明細の件数();
        mvc.perform(get("/orders/opening")).andExpect(status().isOk());

        登録する(見出し + 行).andExpect(status().is3xxRedirection());

        assertThat(jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', m."受注数量"::int, o."受注日", m."納期", m."ステータス")
                FROM "受注明細データ" m JOIN "受注データ" o ON o."受注番号" = m."受注番号"
                WHERE m."取引先コード" = ? AND m."納期" = '2020-02-03'""", String.class, 目印))
                .containsExactly("30 2020-01-06 2020-02-03 受注済");
        登録する(見出し + 行).andExpect(status().isUnprocessableContent());
        assertThat(明細の件数()).isEqualTo(前の件数 + 1);
    }

    @Test
    void 誤りのある行が一つでもあれば_何も登録しない() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 3, 7));
        int 前の件数 = 明細の件数();
        String 正しい行 = 目印 + ",1," + 目印 + ",30,2020-01-06,2020-02-03\n";

        String 画面 = 登録する(見出し + 正しい行
                + "NONE,1," + 目印 + ",1,2020-01-06,2020-02-04\n"
                + 目印 + ",9," + 目印 + ",1,2020-01-07,2020-02-05\n"
                + 目印 + ",1,NONE,1,2020-01-08,2020-02-06\n"
                + 目印 + ",1," + 目印 + ",1,2020-02-09,2020-02-07\n"
                + 正しい行)
                .andExpect(status().isUnprocessableContent())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(画面).contains("顧客を選んでください", "納品先を選んでください", "登録されていない製品コードです",
                "納期は受注日以降にしてください", "1 行にまとめてください");
        assertThat(明細の件数()).isEqualTo(前の件数);
        登録する("顧客,数\n").andExpect(status().isUnprocessableContent());
        登録する(見出し).andExpect(status().isUnprocessableContent());
    }

    private ResultActions 登録する(String 内容) throws Exception {
        return mvc.perform(multipart("/orders/opening")
                .file(new MockMultipartFile("file", "orders.csv", "text/csv", 内容.getBytes(StandardCharsets.UTF_8)))
                .with(csrf()));
    }

    private int 明細の件数() {
        return jdbcTemplate.queryForList("""
                SELECT CAST(COUNT(*) AS INTEGER) FROM "受注明細データ" WHERE "品目コード" = ?""", Integer.class, 目印)
                .getFirst();
    }
}
