package com.example.accounting.journal.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** 取込の CSV の読み取り（US-13）。 */
class 取込ファイルTest {

    private static final String 見出し = "伝票番号,起票日,貸借,勘定科目コード,金額,税区分コード,取引先コード,製品コード,摘要\r\n";

    @Test
    void 行と行の番号と欄を読む() {
        取込ファイル ファイル = 読む(("\uFEFF" + 見出し + "S-1,2027-04-10,借方,11410,110,99,C-001,,\"4 月、\"\"特注\"\"\r\n分\"\r\n"
                + "\r\nS-1,2027-04-10,貸方,41110,110,10,,P-001,売上\r\n").getBytes(StandardCharsets.UTF_8));

        assertThat(ファイル.行().値()).extracting(取込の行::番号).containsExactly(2, 5);
        assertThat(ファイル.行().値().get(0).欄().値()).containsExactly(
                "S-1", "2027-04-10", "借方", "11410", "110", "99", "C-001", "", "4 月、\"特注\"\r\n分");
    }

    @Test
    void Shift_JISのファイルも読む() {
        取込ファイル ファイル = 読む((見出し + "S-1,2027-04-10,借方,11410,110,99,,,売上\n").getBytes(Charset.forName("windows-31j")));

        assertThat(ファイル.行().値()).extracting(行 -> 行.欄().値().get(2)).containsExactly("借方");
    }

    @Test
    void 同じ内容は_同じハッシュになる() {
        byte[] 内容 = (見出し + "S-1,2027-04-10,借方,11410,110,99,,,売上\n").getBytes(StandardCharsets.UTF_8);

        assertThat(読む(内容).ハッシュ()).isEqualTo(取込ファイル.読む("別の名前.csv", 内容).ハッシュ()).matches("[0-9a-f]{64}");
    }

    @Test
    void 見出しが違えば断る() {
        断る("伝票,日付\n1,2\n", "1 行目の見出しを、ひな形と同じにしてください。");
    }

    @Test
    void 行がなければ断る() {
        断る(見出し, "取り込む行がありません。");
    }

    @Test
    void 引用符が閉じていなければ断る() {
        断る(見出し + "S-1,\"2027\n", "引用符（\"）が閉じていません。");
    }

    @Test
    void 行が5000を超えれば断る() {
        断る(見出し + "S-1,2027-04-10,借方,11410,110,99,,,売上\n".repeat(5001), "取り込める行は、5,000 行までです。");
    }

    @Test
    void 読めない文字コードは断る() {
        byte[] 内容 = {(byte) 0x80, (byte) 0xff, (byte) 0xfe};

        assertThatThrownBy(() -> 読む(内容))
                .isInstanceOf(業務ルール違反.class).hasMessage("文字コードは、UTF-8 か Shift_JIS にしてください。");
    }

    private static void 断る(String 本文, String 理由) {
        byte[] 内容 = 本文.getBytes(StandardCharsets.UTF_8);

        assertThatThrownBy(() -> 読む(内容))
                .isInstanceOf(業務ルール違反.class).hasMessage(理由);
    }

    private static 取込ファイル 読む(byte[] 内容) {
        return 取込ファイル.読む("売上.csv", 内容);
    }
}
