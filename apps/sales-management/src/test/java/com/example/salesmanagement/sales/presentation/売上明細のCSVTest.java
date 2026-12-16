package com.example.salesmanagement.sales.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.sales.domain.商品の売上;
import com.example.salesmanagement.sales.domain.日別の売上;
import com.example.salesmanagement.sales.domain.日別の売上の一覧;
import com.example.salesmanagement.shared.商品コード;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 明細の CSV。UTF-8（BOM 付き）。日付・商品区分・商品コード・商品名・数量または重量・金額（税込）・単位（IT5 Q6）。 */
class 売上明細のCSVTest {

    private static final String BOM = "﻿";
    private static final String 見出し = "日付,商品区分,商品コード,商品名,数量または重量,金額（税込）,単位";

    @Test
    void 先頭に_BOM_と見出しを置き_1行ずつ出す() {
        日別の売上の一覧 売上 = 一覧(
                日別(LocalDate.of(2030, 4, 1), 商品("PD1", "黒毛和牛サーロイン", "食肉/g", "320", 3_840)),
                日別(LocalDate.of(2030, 4, 1), 商品("PD2", "ローストビーフ", "加工品/個", "2", 2_000)));

        String csv = 売上明細のCSV.作る(売上);

        assertThat(csv).isEqualTo(BOM + 見出し + "\r\n"
                + "2030-04-01,食肉,PD1,黒毛和牛サーロイン,320,3840,g\r\n"
                + "2030-04-01,加工品,PD2,ローストビーフ,2,2000,個\r\n");
    }

    @Test
    void 明細がなくても見出しは出す() {
        assertThat(売上明細のCSV.作る(一覧())).isEqualTo(BOM + 見出し + "\r\n");
    }

    @Test
    void 取消の行は負の値のまま出す() {
        日別の売上の一覧 売上 = 一覧(日別(LocalDate.of(2030, 4, 2), 商品("PD1", "ハム", "加工品/個", "-1", -864)));

        assertThat(売上明細のCSV.作る(売上)).contains("2030-04-02,加工品,PD1,ハム,-1,-864,個");
    }

    @Test
    void 区切りや引用符や改行を含む文字は引用符で囲む() {
        日別の売上の一覧 売上 = 一覧(日別(LocalDate.of(2030, 4, 1), 商品("PD1", "ハム, \"特選\"\nお徳用", "加工品/個", "1", 100)));

        assertThat(売上明細のCSV.作る(売上)).contains(",\"ハム, \"\"特選\"\"\nお徳用\",");
    }

    @Test
    void 式として読まれる先頭の文字を持つ名前は_先頭に引用符を足して無害にする() {
        for (String 先頭 : List.of("=", "+", "-", "@")) {
            日別の売上の一覧 売上 = 一覧(日別(LocalDate.of(2030, 4, 1), 商品("PD1", 先頭 + "SUM(A1)", "加工品/個", "1", 100)));

            assertThat(売上明細のCSV.作る(売上)).as(先頭).contains(",'" + 先頭 + "SUM(A1)," ).doesNotContain("," + 先頭 + "SUM");
        }
    }

    private static 日別の売上の一覧 一覧(日別の売上... 行) {
        return new 日別の売上の一覧(List.of(行));
    }

    private static 日別の売上 日別(LocalDate 日, 商品の売上 商品) {
        return new 日別の売上(日, 商品);
    }

    /** 区分と単位は「食肉/g」の形で渡す。 */
    private static 商品の売上 商品(String コード, String 名称, String 区分と単位, String 数量, long 金額) {
        String[] 対 = 区分と単位.split("/");
        return new 商品の売上(new 商品コード(コード), 名称, 対[0], 対[1], new BigDecimal(数量), 金額);
    }
}
