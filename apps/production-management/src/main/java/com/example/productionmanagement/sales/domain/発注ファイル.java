package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 顧客の発注ファイル。仮の形式は、見出し「顧客側製品コード,数量,発注日」を持つ CSV で、文字コードは UTF-8 か Shift_JIS。
 */
@ValueObject
public record 発注ファイル(String 名前, String ハッシュ, 取込の行一覧 行) {

    public static final String 見出し = "顧客側製品コード,数量,発注日";

    private static final int 行数の上限 = 500;
    private static final int 名前の上限 = 200;
    private static final int 列の数 = 3;

    public static 発注ファイル 読む(String 名前, byte[] 内容) {
        List<String> 文 = 文字にする(内容).replace("\uFEFF", "").stripTrailing().lines().toList();
        if (文.isEmpty() || !見出し.equals(文.getFirst().replace("\"", "").strip())) {
            throw new 業務ルール違反("1 行目には、見出し「" + 見出し + "」が必要です");
        }
        if (文.size() == 1 || 文.size() > 行数の上限 + 1) {
            throw new 業務ルール違反("明細は、1〜" + 行数の上限 + " 行にしてください");
        }
        return new 発注ファイル(名前.substring(Math.max(0, 名前.length() - 名前の上限)), ハッシュを求める(内容),
                new 取込の行一覧(IntStream.range(1, 文.size()).mapToObj(位置 -> 行にする(位置 + 1, 文.get(位置))).toList()));
    }

    private static 取込の行 行にする(int 行番号, String 文) {
        String[] 列 = 文.split(",", -1);
        if (列.length != 列の数) {
            return new 取込の行(行番号, 文.strip(), "", "");
        }
        return new 取込の行(行番号, 値(列[0]), 値(列[1]), 値(列[2]));
    }

    private static String 値(String 列) {
        return 列.replace("\"", "").strip();
    }

    private static String 文字にする(byte[] 内容) {
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(内容)).toString();
        } catch (CharacterCodingException _) {
            return new String(内容, Charset.forName("windows-31j"));
        }
    }

    private static String ハッシュを求める(byte[] 内容) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(内容));
        } catch (NoSuchAlgorithmException 例外) {
            throw new IllegalStateException(例外);
        }
    }
}
