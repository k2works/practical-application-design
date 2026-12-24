package com.example.salesmanagement.retail.presentation;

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
import com.example.salesmanagement.sales.domain.発生元の伝票;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** 販売ごとの明細の CSV（IT7 Q14）。販売・取消・後入力の行を出し、金額の合計は売上の合計と一致する。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 販売ごとの明細CSVAPITest {

    private static final String 見出し =
            "販売番号,控え番号,販売日時,種別,後入力,行,商品コード,商品名,数量または重量,単位,金額（税込）";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    private String 商品;

    @BeforeEach
    void 商品を用意する() {
        商品 = 商品登録.登録する(
                new 商品の内容(
                        new 商品名("販売ごとの CSV の商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }

    @Autowired
    private 売上リポジトリ 売上;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 販売ごとの行を返し_後入力には印が付く() throws Exception {
        LocalDate 日 = LocalDate.of(2044, 5, 7);
        String 通常 = 仕込む(日.atTime(10, 0));
        String 後入力 = 販売の仕込み.仕込む(jdbc, 商品, 日.atTime(11, 30, 5), true);

        String csv = 取得する(日, 日);

        assertThat(csv).startsWith("﻿" + 見出し + "\r\n");
        assertThat(行(csv)).containsExactly(
                通常 + ",,2044-05-07 10:00:00,販売,,1," + 商品 + ",仕込みの商品,1,個,864",
                後入力 + ",R-" + 後入力 + ",2044-05-07 11:30:05,販売,後入力,1," + 商品 + ",仕込みの商品,1,個,864");
    }

    @Test
    void 取消は取り消した日時の負の行で出て_元の販売の行も残る() throws Exception {
        LocalDate 販売日 = LocalDate.of(2044, 6, 10);
        String 番号 = 仕込む(販売日.atTime(10, 0));
        取り消す(番号, 販売日.plusDays(1).atTime(9, 0));

        String csv = 取得する(販売日, 販売日.plusDays(1));

        assertThat(行(csv)).containsExactly(
                番号 + ",,2044-06-10 10:00:00,販売,,1," + 商品 + ",仕込みの商品,1,個,864",
                番号 + ",,2044-06-11 09:00:00,取消,,1," + 商品 + ",仕込みの商品,-1,個,-864");
    }

    @Test
    void 金額の合計は同じ期間の売上の合計と一致する() throws Exception {
        LocalDate 日 = LocalDate.of(2044, 7, 8);
        仕込む(日.atTime(10, 0));
        取り消す(仕込む(日.atTime(11, 0)), 日.atTime(12, 0));

        String csv = 取得する(日, 日);

        assertThat(行(csv).stream().mapToLong(行 -> Long.parseLong(行.substring(行.lastIndexOf(',') + 1))).sum())
                .isEqualTo(864);
        assertThat(mockMvc.perform(get("/api/v1/sales/summary").param("from", 日.toString()).param("to", 日.toString()))
                .andReturn().getResponse().getContentAsString()).contains("\"total\":864");
    }

    @Test
    void ファイル名と文字コードを返す() throws Exception {
        mockMvc.perform(get("/api/v1/sales/sale-details.csv").param("from", "2044-08-01").param("to", "2044-08-02"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv;charset=UTF-8"))
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=\"sale-details_2044-08-01_2044-08-02.csv\""));
    }

    @Test
    void 上限を超える期間は_画面から開いたとき売上の画面へ戻し_APIには422で返す() throws Exception {
        LocalDate 日 = LocalDate.of(2046, 4, 5);
        String 番号 = 販売の仕込み.仕込む(jdbc, 商品, 日.atTime(9, 0));
        jdbc.update("INSERT INTO \"店頭販売明細\" (\"店頭販売ID\", \"行番号\", \"商品コード\", \"商品名\","
                + " \"販売単位\", \"数量\", \"単位\", \"単価\", \"金額\", \"税区分\", \"消費税率\", \"消費税額\","
                + " \"作成者\", \"更新者\") SELECT s.\"ID\", g, ?, '仕込みの商品', CAST('個数売り' AS \"販売単位\"),"
                + " 1, '個', 800, 800, CAST('外税' AS \"税区分\"), 8, 64, 't', 't'"
                + " FROM \"店頭販売データ\" s, SYSTEM_RANGE(2, ?) r(g) WHERE s.\"店頭販売番号\" = ?",
                商品, 10_001, 番号);
        String 期間 = "?from=" + 日 + "&to=" + 日;

        mockMvc.perform(get("/api/v1/sales/sale-details.csv" + 期間).accept("text/html"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location",
                        "/sales-dashboard?from=" + 日 + "&to=" + 日 + "&unit=range&csv=too-large"));
        mockMvc.perform(get("/api/v1/sales/sale-details.csv" + 期間))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void 期間が正しくなければ断る() throws Exception {
        mockMvc.perform(get("/api/v1/sales/sale-details.csv").param("from", "2044-01-01").param("to", "2045-01-02"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void 出力を監査に残し_備考に個人情報を書かない() throws Exception {
        mockMvc.perform(get("/api/v1/sales/sale-details.csv").param("from", "2044-09-01").param("to", "2044-09-02"))
                .andExpect(status().isOk());

        assertThat(jdbc.queryForObject(
                "SELECT COALESCE(\"備考\", '') FROM \"監査ログデータ\" WHERE \"テーブル名\" = '店頭販売データ'"
                        + " AND \"レコードID\" = ? ORDER BY \"ID\" DESC LIMIT 1", String.class, "2044-09-01〜2044-09-02"))
                .isEqualTo("販売ごとの明細を CSV で出力");
    }

    private String 取得する(LocalDate 開始, LocalDate 終了) throws Exception {
        byte[] 本文 = mockMvc.perform(get("/api/v1/sales/sale-details.csv")
                        .param("from", 開始.toString()).param("to", 終了.toString()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        return new String(本文, StandardCharsets.UTF_8);
    }

    private static List<String> 行(String csv) {
        return Arrays.stream(csv.substring(1).split("\r\n")).skip(1).toList();
    }

    private String 仕込む(LocalDateTime 日時) {
        return 販売の仕込み.仕込む(jdbc, 商品, 日時);
    }

    private void 取り消す(String 販売番号, LocalDateTime 取消日時) {
        long 販売ID = Objects.requireNonNull(jdbc.queryForObject(
                "SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?", Long.class, 販売番号));
        long 赤伝 = 売上.打ち消す(発生元の伝票.店頭販売(販売番号), 取消日時.toLocalDate(), "EMP-002");
        jdbc.update("INSERT INTO \"店頭販売取消データ\" (\"店頭販売ID\", \"取消理由\", \"取消日時\","
                + " \"取消者コード\", \"赤伝売上ID\", \"作成者\", \"更新者\")"
                + " VALUES (?, '入力の誤り', ?, 'EMP-002', ?, 't', 't')", 販売ID, 取消日時, 赤伝);
    }
}
