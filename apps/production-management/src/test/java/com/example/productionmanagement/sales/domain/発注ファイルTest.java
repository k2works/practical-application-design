package com.example.productionmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.shared.業務ルール違反;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 発注ファイル（仮の CSV 形式）の読み方。 */
class 発注ファイルTest {

    private static final String 内容 = "顧客側製品コード,数量,発注日\r\n\"品番-1\", 10 ,2027/02/22\r\n崩れた行\r\n\r\n";

    @Tag("US-07-AC1")
    @Test
    void UTF8とShiftJISの_どちらも読める() {
        for (Charset 文字コード : new Charset[] {StandardCharsets.UTF_8, Charset.forName("windows-31j")}) {
            発注ファイル ファイル = 発注ファイル.読む("a.csv", 内容.getBytes(文字コード));

            assertThat(ファイル.行().値()).containsExactly(
                    new 取込の行(2, "品番-1", "10", "2027/02/22"), new 取込の行(3, "崩れた行", "", ""));
            assertThat(ファイル.ハッシュ()).hasSize(64);
        }
        assertThat(発注ファイル.読む("a.csv", ("\uFEFF" + 内容).getBytes(StandardCharsets.UTF_8)).行().値()).hasSize(2);
    }

    @Test
    void 見出しがないか_明細がなければ_読まない() {
        byte[] 見出し違い = "code,qty,date\nA,1,2027-02-22".getBytes(StandardCharsets.UTF_8);
        byte[] 明細なし = 発注ファイル.見出し.getBytes(StandardCharsets.UTF_8);

        assertThatThrownBy(() -> 発注ファイル.読む("a.csv", 見出し違い))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("見出し");
        assertThatThrownBy(() -> 発注ファイル.読む("a.csv", 明細なし)).hasMessageContaining("明細は");
    }
}
