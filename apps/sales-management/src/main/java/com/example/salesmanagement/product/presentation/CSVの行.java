package com.example.salesmanagement.product.presentation;

import java.util.List;

/**
 * CSV の 1 行。行番号は、ファイルの中でその行が始まる行で、見出しが 1。
 */
record CSVの行(int 行番号, List<String> 欄) {

    CSVの行 {
        欄 = List.copyOf(欄);
    }

    /** 次の行が始まる行番号。引用符の中の改行の分も進める。 */
    int 次の行番号() {
        return 行番号 + 1 + (int) String.join("", 欄).chars().filter(文字 -> 文字 == '\n').count();
    }

    boolean 空である() {
        return 欄.stream().allMatch(String::isBlank);
    }
}
