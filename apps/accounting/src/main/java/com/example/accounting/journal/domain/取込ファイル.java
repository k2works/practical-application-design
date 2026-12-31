package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取込ファイル。CSV の内容は保存せず、名前と、内容のハッシュと、行を持つ（データモデル 5.6）。 */
@ValueObject
public record 取込ファイル(String 名前, String ハッシュ, 取込の行一覧 行) {

    private static final List<String> 見出し =
            List.of("伝票番号", "起票日", "貸借", "勘定科目コード", "金額", "税区分コード", "取引先コード", "製品コード", "摘要");
    private static final int 行数の上限 = 5000;
    private static final int 名前の上限 = 200;

    /**
     * UTF-8 か Shift_JIS の CSV を読む。
     *
     * @throws 業務ルール違反 ファイル全体が読めないとき
     */
    public static 取込ファイル 読む(String 名前, byte[] 内容) {
        取込の行一覧 全部の行 = CSVの読み取り.行に分ける(文字にする(内容));
        if (!全部の行.先頭の欄が(見出し)) {
            throw new 業務ルール違反("1 行目の見出しを、ひな形と同じにしてください。");
        }
        取込の行一覧 行 = 全部の行.先頭を除く();
        if (行.値().isEmpty()) {
            throw new 業務ルール違反("取り込む行がありません。");
        }
        if (行.件数() > 行数の上限) {
            throw new 業務ルール違反("取り込める行は、%,d 行までです。".formatted(行数の上限));
        }
        String 残す名前 = 名前.length() > 名前の上限 ? 名前.substring(名前.length() - 名前の上限) : 名前;
        return new 取込ファイル(残す名前, ハッシュにする(内容), 行);
    }

    /** 列の数は、見出しと同じ。 */
    static int 列の数() {
        return 見出し.size();
    }

    private static String 文字にする(byte[] 内容) {
        return Stream.of(StandardCharsets.UTF_8, Charset.forName("windows-31j"))
                .flatMap(文字コード -> 読めれば(内容, 文字コード).stream())
                .findFirst()
                .map(文 -> 文.startsWith("\uFEFF") ? 文.substring(1) : 文)
                .orElseThrow(() -> new 業務ルール違反("文字コードは、UTF-8 か Shift_JIS にしてください。"));
    }

    private static Optional<String> 読めれば(byte[] 内容, Charset 文字コード) {
        try {
            return Optional.of(文字コード.newDecoder().decode(ByteBuffer.wrap(内容)).toString());
        } catch (CharacterCodingException _) {
            return Optional.empty();
        }
    }

    private static String ハッシュにする(byte[] 内容) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(内容));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
