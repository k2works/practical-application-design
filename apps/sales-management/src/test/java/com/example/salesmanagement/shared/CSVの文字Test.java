package com.example.salesmanagement.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** CSV の文字の列：式として読まれる先頭の文字を無害にし、区切りや引用符を含めば囲む。 */
class CSVの文字Test {

    @ParameterizedTest
    @ValueSource(strings = {"=1+1", "+1", "-1", "@SUM"})
    void 式として読まれる先頭の文字には_引用符の前の記号を足す(String 値) {
        assertThat(CSVの文字.書く(値)).isEqualTo("'" + 値);
    }

    @Test
    void 先頭がタブやCRでも式として読まれない() {
        assertThat(CSVの文字.書く("\t=1")).isEqualTo("'\t=1");
        assertThat(CSVの文字.書く("\r=1")).isEqualTo("\"'\r=1\"");
    }

    @Test
    void 区切りや引用符や改行を含めば引用符で囲み_引用符は二重にする() {
        assertThat(CSVの文字.書く("a,b")).isEqualTo("\"a,b\"");
        assertThat(CSVの文字.書く("a\"b")).isEqualTo("\"a\"\"b\"");
        assertThat(CSVの文字.書く("a\nb")).isEqualTo("\"a\nb\"");
    }

    @Test
    void ふつうの文字と空の文字はそのまま() {
        assertThat(CSVの文字.書く("顧客")).isEqualTo("顧客");
        assertThat(CSVの文字.書く("")).isEmpty();
    }
}
