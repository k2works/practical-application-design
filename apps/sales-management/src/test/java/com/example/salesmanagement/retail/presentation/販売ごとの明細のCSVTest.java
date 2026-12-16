package com.example.salesmanagement.retail.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.retail.domain.販売ごとの明細の一覧;
import com.example.salesmanagement.retail.domain.販売ごとの明細の行;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 販売ごとの明細の CSV。BOM 付き、日時は空白区切り、取消は負、後入力は印を付ける。 */
class 販売ごとの明細のCSVTest {

    private static final String BOM = String.valueOf((char) 0xFEFF);
    private static final String 見出し =
            "販売番号,控え番号,販売日時,種別,後入力,行,商品コード,商品名,数量または重量,単位,金額（税込）";
    private static final LocalDateTime 日時 = LocalDateTime.of(2030, 4, 2, 9, 5, 7);

    @Test
    void 見出しだけを返す() {
        assertThat(販売ごとの明細のCSV.作る(new 販売ごとの明細の一覧(List.of())))
                .isEqualTo(BOM + 見出し + "\r\n");
    }

    @Test
    void 販売の行は日時を空白区切りで書き_後入力でなければ印は空() {
        String csv = 販売ごとの明細のCSV.作る(一覧(行("S-1", false, false, "2.50", 864)));

        assertThat(csv).contains("\r\nS-1,,2030-04-02 09:05:07,販売,,1,PD1,ハム,2.5,kg,864\r\n");
    }

    @Test
    void 取消の行は種別が取消で_金額と数量は負のまま書く() {
        String csv = 販売ごとの明細のCSV.作る(一覧(行("S-1", true, false, "-1", -864)));

        assertThat(csv).contains("S-1,,2030-04-02 09:05:07,取消,,1,PD1,ハム,-1,kg,-864");
    }

    @Test
    void 後入力の販売には印を付ける() {
        String csv = 販売ごとの明細のCSV.作る(一覧(行("S-2", false, true, "1", 864)));

        assertThat(csv).contains("S-2,R-100,2030-04-02 09:05:07,販売,後入力,1,");
    }

    @Test
    void 式として読まれる商品名は無害にする() {
        String csv = 販売ごとの明細のCSV.作る(一覧(new 販売ごとの明細の行(
                "S-3", null, 日時, false, false, 1, "PD1", "=SUM(A1)", BigDecimal.ONE, "個", 864)));

        assertThat(csv).contains(",'=SUM(A1),");
    }

    private static 販売ごとの明細の一覧 一覧(販売ごとの明細の行 行) {
        return new 販売ごとの明細の一覧(List.of(行));
    }

    private static 販売ごとの明細の行 行(String 番号, boolean 取消, boolean 後入力, String 数量, long 金額) {
        return new 販売ごとの明細の行(番号, 後入力 ? "R-100" : null, 日時, 取消, 後入力, 1, "PD1", "ハム", new BigDecimal(数量), "kg", 金額);
    }
}
