package com.example.salesmanagement.product.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

/** 件数と大きさの上限の境界。 */
class 商品のCSVTest {

    private static final String 見出し = 商品のCSV.見出し + "\n";
    private static final String 行 = "ハム,はむ,加工品,個数売り,冷蔵,1200,外税,軽減税率,切り捨て,,\n";
    private static final int 一メガバイト = 1024 * 1024;

    @Test
    void 千行ちょうどは読み千一行は断る() {
        assertThat(読む(見出し + 行.repeat(1000) + "\n\n").商品().件数()).isEqualTo(1000);

        String 千一行 = 見出し + 行.repeat(1001);

        assertThatThrownBy(() -> 読む(千一行))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageStartingWith("商品は 1,000 行までです");
    }

    @Test
    void カンマや改行だけの大きなファイルは行が多すぎると断る() {
        String カンマだけ = 見出し + ",".repeat(一メガバイト - 200);
        String 改行だけ = 見出し + "\n".repeat(一メガバイト - 200);

        assertThatThrownBy(() -> 読む(カンマだけ))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageStartingWith("商品は 1,000 行までです");
        assertThatThrownBy(() -> 読む(改行だけ))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageStartingWith("商品は 1,000 行までです");
    }

    @Test
    void 引用符の中に二重の引用符がとても多くても読める() {
        String 欄 = "\"" + "\"\"".repeat(300_000) + "\"";

        assertThat(読む(見出し + 欄 + ",はむ,加工品,個数売り,冷蔵,1200,外税,軽減税率,切り捨て,,\n").読めない行().件数())
                .isEqualTo(1);
    }

    @Test
    void 一メガバイトちょうどは読み一バイトでも超えると断る() {
        int 余り = 一メガバイト - (見出し + 行).getBytes(StandardCharsets.UTF_8).length;

        assertThat(読む(見出し + 行 + "\n".repeat(Math.min(余り, 5_000)) + " ".repeat(余り - Math.min(余り, 5_000)))
                .商品().件数()).isEqualTo(1);
        String 超える = 見出し + 行 + " ".repeat(余り + 1);
        assertThatThrownBy(() -> 読む(超える))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("ファイルは 1 MB までです");
    }

    private static com.example.salesmanagement.product.application.取込のファイル 読む(String 中身) {
        return 商品のCSV.読む(new MockMultipartFile("file", 中身.getBytes(StandardCharsets.UTF_8)));
    }
}
