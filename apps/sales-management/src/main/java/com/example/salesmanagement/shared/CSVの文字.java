package com.example.salesmanagement.shared;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * CSV に書く文字の列の 1 つの値。式として読まれる先頭の文字（= + - @、タブ、CR）の前に ' を足して無害にし、
 * 区切りや引用符を含めば引用符で囲む。ファイルの約束は、UTF-8（BOM 付き）で Excel でも文字化けしないこと、
 * 行は CRLF で区切ること。
 */
@ValueObject
public record CSVの文字(String 値) {

    /** ファイルの先頭に置く BOM。 */
    public static final String BOM = String.valueOf((char) 0xFEFF);

    /** 行の区切り。 */
    public static final String 改行 = "\r\n";

    private static final String 式の先頭 = "=+-@\t\r";

    /** この値を、式として読まれず、区切りを壊さない形で書く。 */
    public String 書く() {
        String 無害 = !値.isEmpty() && 式の先頭.indexOf(値.charAt(0)) >= 0 ? "'" + 値 : 値;
        boolean 囲む = 無害.contains(",") || 無害.contains("\"") || 無害.contains("\n") || 無害.contains("\r");
        return 囲む ? "\"" + 無害.replace("\"", "\"\"") + "\"" : 無害;
    }

    private static final DateTimeFormatter 日時の形式 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 日時を、画面と同じ「日付 空白 時刻」（秒まで）で書く。CSV の日時はこの 1 つの書き方にそろえる（IT7 Q17）。 */
    public static String 日時(LocalDateTime 日時) {
        return 日時の形式.format(日時);
    }

    /** 数量を、末尾の 0 と指数を除いた普通の書き方（2.50 は 2.5、1E+1 は 10）で書く。 */
    public static String 数(BigDecimal 数量) {
        BigDecimal 整えた = 数量.stripTrailingZeros();
        return (整えた.scale() < 0 ? 整えた.setScale(0) : 整えた).toPlainString();
    }

    /** 値を書く（`new CSVの文字(値).書く()` の短い書き方）。 */
    public static String 書く(String 値) {
        return new CSVの文字(値).書く();
    }
}
