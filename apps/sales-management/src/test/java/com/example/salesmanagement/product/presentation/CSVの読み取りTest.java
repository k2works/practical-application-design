package com.example.salesmanagement.product.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.junit.jupiter.api.Test;

class CSVの読み取りTest {

    @Test
    void 引用符の中のカンマと改行と二重の引用符を値にし行番号はファイルの行で数える() {
        List<CSVの行> 行一覧 = CSVの読み取り.読む("a,\"b,c\",\"d\ne\"\r\n\"f\"\"g\",,\nh");

        assertThat(行一覧).containsExactly(
                new CSVの行(1, List.of("a", "b,c", "d\ne")),
                new CSVの行(3, List.of("f\"g", "", "")),
                new CSVの行(4, List.of("h")));
    }

    @Test
    void 最後の改行のあとに行を作らず末尾の空の欄は残す() {
        assertThat(CSVの読み取り.読む("a,b\n")).containsExactly(new CSVの行(1, List.of("a", "b")));
        assertThat(CSVの読み取り.読む("a,")).containsExactly(new CSVの行(1, List.of("a", "")));
        assertThat(CSVの読み取り.読む("")).isEmpty();
    }

    @Test
    void 閉じていない引用符と欄の途中の引用符は行番号を付けて断る() {
        assertThatThrownBy(() -> CSVの読み取り.読む("a\n\"b\nc"))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageStartingWith("2 行目: 引用符（\"）の使い方が正しくありません");
        assertThatThrownBy(() -> CSVの読み取り.読む("a\"b\"\n"))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageStartingWith("1 行目: ");
    }
}
