package com.example.productionmanagement.export.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.確定したロットの用意;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;
import com.example.productionmanagement.database.出荷待ちの用意;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.shipping.application.納品の登録;
import com.example.productionmanagement.shipping.domain.出荷番号;
import com.example.productionmanagement.shipping.domain.納品実績;
import java.time.ZoneId;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = {"営業", "品質管理課"})
class 原価データの出力Test {

    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 納品の登録 納品;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 検査済のロットを用意する() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, "LT-" + 目印);
        mvc.perform(post("/production-lots/LT-" + 目印 + "/inspection").with(csrf())
                        .param("request", UUID.randomUUID().toString()).param("passed", "100")
                        .param("inspector", "WK-" + 目印))
                .andExpect(status().is3xxRedirection());
    }

    @Tag("US-54-AC1")
    @Test
    void 工程実績と製品在庫と資材の受払を_CSVで出力し_監査ログに残る() throws Exception {
        assertThat(出力("results")).contains("LT-" + 目印, "プレス加工", "担当 " + 目印);
        assertThat(出力("products")).contains("製品 " + 目印 + ",100");
        assertThat(出力("materials")).startsWith("﻿日付,区分,");
        assertThat(jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM "監査ログデータ" WHERE "テーブル名" = 'エクスポート'""", Integer.class))
                .isGreaterThanOrEqualTo(3);
    }

    @Test
    void 手直しの完了は区別して出し_資材の払出は作業した日で区切り_単位を付ける() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO "工程実績データ" ("実績番号", "作業指示番号", "工順", "実績連番", "実績区分", "加工数", "段取時間",
                    "発生日時", "入力日時", "担当者コード", "確定要求ID", "手直し", "作成者", "更新者")
                VALUES (?, ?, 3, 2, '完了', 10, 0, TIMESTAMP '1998-03-16 10:00', now(), ?, gen_random_uuid(),
                    TRUE, 'test', 'test')""", "RW-" + 目印, "LT-" + 目印, "WK-" + 目印);
        jdbcTemplate.update("""
                INSERT INTO "在庫情報" ("場所コード", "品目コード", "在庫開始日", "作成者", "更新者")
                VALUES ('WH-MATERIAL', ?, DATE '1998-03-16', 'test', 'test')""", 目印);
        jdbcTemplate.update("""
                INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時",
                    "工程実績ID", "作成者", "更新者")
                SELECT z."ID", 1, '払出', -2, 0, now(), r."ID", 'test', 'test'
                FROM "在庫情報" z, "工程実績データ" r
                WHERE z."場所コード" = 'WH-MATERIAL' AND z."品目コード" = ? AND r."実績番号" = ?""", 目印, "RW-" + 目印);

        assertThat(出力("results", "1998-03-16")).contains(",10,手直し,0,");
        assertThat(出力("materials", "1998-03-16")).contains("1998-03-16,払出," + 目印 + ",製品 " + 目印 + ",-2.0000,");
        assertThat(出力("materials", "1998-03-16")).startsWith("\uFEFF日付,区分,資材コード,資材名,増減数,単位");
    }

    @Test
    void 製品在庫は_出荷日で区切る() throws Exception {
        String 別の目印 = UUID.randomUUID().toString().substring(0, 8);
        LocalDate 昨日 = LocalDate.now(ZoneId.of("Asia/Tokyo")).minusDays(1);
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, 別の目印);
        SecurityContextHolder.setContext(TestSecurityContextHolder.getContext());
        納品.登録する(new 出荷番号(出荷待ちの用意.出荷を指示する(jdbcTemplate, 別の目印)),
                new 納品実績(昨日, 昨日, 確定要求ID.読む(UUID.randomUUID().toString())));

        assertThat(出力("products", 昨日.toString())).contains("製品 " + 別の目印 + ",-100");
    }

    @Test
    void 開始日が終了日より後なら出力しない() throws Exception {
        mvc.perform(post("/exports").with(csrf()).param("kind", "results")
                        .param("from", "2039-02-02").param("to", "2039-02-01"))
                .andExpect(status().isUnprocessableContent());
    }

    private String 出力(String 種類, String 日) throws Exception {
        return mvc.perform(post("/exports").with(csrf()).param("kind", 種類).param("from", 日).param("to", 日))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    private String 出力(String 種類) throws Exception {
        return mvc.perform(post("/exports").with(csrf()).param("kind", 種類)
                        .param("from", "2000-01-01").param("to", "2099-12-31"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", Matchers.containsString("attachment")))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }
}
