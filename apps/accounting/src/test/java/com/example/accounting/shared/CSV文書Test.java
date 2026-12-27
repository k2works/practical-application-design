package com.example.accounting.shared;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CSV文書Test {

    @Test
    void BOM付きのUTF8で_行はCRLFで終える() {
        assertThat(文字列(CSV文書.始め().行(CSV欄.文字("科目"), CSV欄.空()).行(CSV欄.文字("a"), CSV欄.文字("b"))))
                .isEqualTo("\uFEFF科目,\r\na,b\r\n");
    }

    @Test
    void 区切りや改行や引用符のある欄は_引用符で囲む() {
        assertThat(文字列(CSV文書.始め().行(CSV欄.文字("a,b"), CSV欄.文字("\"c\""), CSV欄.文字("d\ne"))))
                .isEqualTo("\uFEFF\"a,b\",\"\"\"c\"\"\",\"d\ne\"\r\n");
    }

    @ParameterizedTest
    @CsvSource(quoteCharacter = '|', value = {
        "=SUM(A1), '=SUM(A1)", "+81, '+81", "-値引き, '-値引き", "@cmd, '@cmd", "a=b, a=b"})
    void 数式に見える文字の欄は_先頭に引用符を足す(String 値, String 期待) {
        assertThat(文字列(CSV文書.始め().行(CSV欄.文字(値)))).isEqualTo("\uFEFF" + 期待 + "\r\n");
    }

    @Test
    void 金額は区切りのない整数で_マイナスはそのまま出す() {
        assertThat(文字列(CSV文書.始め().行(CSV欄.金額(金額.円(1_234_567)), CSV欄.金額(金額.円(-500)))))
                .isEqualTo("\uFEFF1234567,-500\r\n");
    }

    private static String 文字列(CSV文書 文書) {
        return new String(文書.バイト列(), StandardCharsets.UTF_8);
    }
}
