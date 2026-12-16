package com.example.salesmanagement.sales.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** 明細の CSV（US-20）。BOM 付きの UTF-8 で、日付・商品ごとの行を出し、金額の列の合計が売上の合計と一致する。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 売上明細CSVAPITest {

    private static final String 見出し = "日付,商品区分,商品コード,商品名,数量または重量,金額（税込）,単位";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 売上リポジトリ 売上;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 文字コードと見出しと行を返し_金額の合計は売上の合計と一致する() throws Exception {
        LocalDate 日 = LocalDate.of(2043, 5, 7);
        String 食肉 = 商品を登録する(商品区分.食肉, 販売単位.計量売り);
        String 加工品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        仕込む(食肉, 日);
        仕込む(加工品, 日);
        仕込む(加工品, 日.plusDays(1));

        byte[] 本文 = mockMvc.perform(get("/api/v1/sales/details.csv").param("from", 日.toString())
                        .param("to", 日.plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv;charset=UTF-8"))
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=\"sales_2043-05-07_2043-05-08.csv\""))
                .andReturn().getResponse().getContentAsByteArray();

        String csv = new String(本文, StandardCharsets.UTF_8);
        assertThat(csv).startsWith("﻿" + 見出し + "\r\n");
        List<String> 行 = Arrays.stream(csv.substring(1).split("\r\n")).skip(1).toList();
        assertThat(行).hasSize(3);
        assertThat(行.get(0)).startsWith("2043-05-07,").contains("," + 食肉 + ",").endsWith(",864,個");
        assertThat(行.stream().mapToLong(明細 -> Long.parseLong(明細.split(",")[5])).sum()).isEqualTo(2592);
    }

    @Test
    void 取消は取り消した日に負の行で出る() throws Exception {
        LocalDate 販売日 = LocalDate.of(2043, 6, 10);
        LocalDate 取消日 = 販売日.plusDays(1);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        取り消す(仕込む(商品, 販売日), 取消日);

        String csv = mockMvc.perform(get("/api/v1/sales/details.csv")
                        .param("from", 販売日.toString()).param("to", 取消日.toString()))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(csv).contains("2043-06-10,加工品," + 商品 + ",仕込みの商品,1,864,個")
                .contains("2043-06-11,加工品," + 商品 + ",仕込みの商品,-1,-864,個");
    }

    @Test
    void 期間が正しくなければ断る() throws Exception {
        mockMvc.perform(get("/api/v1/sales/details.csv").param("from", "2043-01-01").param("to", "2044-01-02"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void 出力を監査に残し_備考に個人情報を書かない() throws Exception {
        mockMvc.perform(get("/api/v1/sales/details.csv").param("from", "2043-09-01").param("to", "2043-09-02"))
                .andExpect(status().isOk());

        assertThat(jdbc.queryForObject(
                "SELECT COALESCE(\"備考\", '') FROM \"監査ログデータ\" WHERE \"テーブル名\" = '売上データ'"
                        + " AND \"レコードID\" = ? ORDER BY \"ID\" DESC LIMIT 1", String.class, "2043-09-01〜2043-09-02"))
                .isEqualTo("売上の明細を CSV で出力");
    }

    private String 仕込む(String 商品, LocalDate 日) {
        return 販売の仕込み.仕込む(jdbc, 商品, 日.atTime(10, 0));
    }

    private void 取り消す(String 販売番号, LocalDate 取消日) {
        long 販売ID = Objects.requireNonNull(jdbc.queryForObject(
                "SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?", Long.class, 販売番号));
        売上.打ち消す(販売ID, 取消日, "EMP-002");
    }

    private String 商品を登録する(商品区分 区分, 販売単位 単位) {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("CSV の商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(区分, 単位, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
