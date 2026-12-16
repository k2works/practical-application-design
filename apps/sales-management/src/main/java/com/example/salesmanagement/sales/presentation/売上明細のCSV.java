package com.example.salesmanagement.sales.presentation;

import com.example.salesmanagement.sales.domain.商品の売上;
import com.example.salesmanagement.sales.domain.日別の売上;
import com.example.salesmanagement.sales.domain.日別の売上の一覧;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 売上の明細の CSV。UTF-8（BOM 付き）で、Excel でも文字化けしない（IT5 Q6）。
 * 文字の列は、式として読まれる先頭の文字（= + - @）の前に ' を足して無害にし、区切りや引用符を含めば引用符で囲む。
 */
public final class 売上明細のCSV {

    private static final String BOM = "\uFEFF";
    private static final String 改行 = "\r\n";
    private static final List<String> 見出し = List.of(
            "日付", "商品区分", "商品コード", "商品名", "数量または重量", "金額（税込）", "単位");
    private static final String 式の先頭 = "=+-@";

    private 売上明細のCSV() {
    }

    public static String 作る(日別の売上の一覧 売上) {
        StringBuilder csv = new StringBuilder(BOM).append(String.join(",", 見出し)).append(改行);
        for (日別の売上 日別 : 売上) {
            csv.append(行(日別)).append(改行);
        }
        return csv.toString();
    }

    private static String 行(日別の売上 日別) {
        商品の売上 商品 = 日別.商品();
        return List.of(
                        日別.日().toString(),
                        文字(商品.区分()),
                        文字(商品.商品コード().値()),
                        文字(商品.商品名()),
                        数(商品.数量()),
                        Long.toString(商品.金額()),
                        文字(商品.単位()))
                .stream()
                .collect(Collectors.joining(","));
    }

    private static String 数(BigDecimal 数量) {
        BigDecimal 整えた = 数量.stripTrailingZeros();
        return (整えた.scale() < 0 ? 整えた.setScale(0) : 整えた).toPlainString();
    }

    private static String 文字(String 値) {
        String 無害 = !値.isEmpty() && 式の先頭.indexOf(値.charAt(0)) >= 0 ? "'" + 値 : 値;
        boolean 囲む = 無害.contains(",") || 無害.contains("\"") || 無害.contains("\n") || 無害.contains("\r");
        return 囲む ? "\"" + 無害.replace("\"", "\"\"") + "\"" : 無害;
    }
}
