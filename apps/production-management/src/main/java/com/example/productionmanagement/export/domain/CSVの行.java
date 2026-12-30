package com.example.productionmanagement.export.domain;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/** CSV の 1 行。 */
@ValueObject
public record CSVの行(List<String> 値) {

    /** 表計算ソフトが式とみなす文字で始まる値。数は除く。 */
    private static final Pattern 式の始まり = Pattern.compile("^(?!-?\\d+(\\.\\d+)?$)[=+\\-@\t\r].*", Pattern.DOTALL);
    private static final Pattern 囲む文字 = Pattern.compile("[\",\r\n]");

    public CSVの行 {
        値 = List.copyOf(値);
    }

    String 文字列() {
        return 値.stream().map(CSVの行::項目).collect(Collectors.joining(",", "", "\r\n"));
    }

    private static String 項目(String 値) {
        String 安全 = 式の始まり.matcher(値).matches() ? "'" + 値 : 値;
        return 囲む文字.matcher(安全).find() ? "\"" + 安全.replace("\"", "\"\"") + "\"" : 安全;
    }
}
