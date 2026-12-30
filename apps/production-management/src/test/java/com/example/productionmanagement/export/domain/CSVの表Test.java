package com.example.productionmanagement.export.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class CSVの表Test {

    @Test
    void 区切りと引用符を含む値は囲み_式とみなされる文字で始まる値は文字にする() {
        CSVの表 表 = new CSVの表(List.of(new CSVの行(List.of("製品名", "数")),
                new CSVの行(List.of("灰皿,小 \"A\"", "-3")),
                new CSVの行(List.of("=1+1", "@x"))));

        assertThat(表.文字列()).isEqualTo(
                "製品名,数\r\n\"灰皿,小 \"\"A\"\"\",-3\r\n'=1+1,'@x\r\n");
    }
}
