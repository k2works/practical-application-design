package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.shared.CSVの列;
import com.example.productionmanagement.shared.CSVの文;
import com.example.productionmanagement.shared.業務ルール違反;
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
        CSVの文 読んだ文 = CSVの文.読む(内容);
        if (!読んだ文.見出しが(見出し)) {
            throw new 業務ルール違反("1 行目には、見出し「" + 見出し + "」が必要です");
        }
        List<String> 文 = 読んだ文.行();
        if (文.size() == 1 || 文.size() > 行数の上限 + 1) {
            throw new 業務ルール違反("明細は、1〜" + 行数の上限 + " 行にしてください");
        }
        return new 発注ファイル(名前.substring(Math.max(0, 名前.length() - 名前の上限)), ハッシュを求める(内容),
                new 取込の行一覧(IntStream.range(1, 文.size()).mapToObj(位置 -> 行にする(位置 + 1, 文.get(位置))).toList()));
    }

    private static 取込の行 行にする(int 行番号, String 文) {
        CSVの列 列 = CSVの文.列(文);
        if (列.数が違う(列の数)) {
            return new 取込の行(行番号, 文.strip(), "", "");
        }
        return new 取込の行(行番号, 列.番目(0), 列.番目(1), 列.番目(2));
    }

    private static String ハッシュを求める(byte[] 内容) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(内容));
        } catch (NoSuchAlgorithmException 例外) {
            throw new IllegalStateException(例外);
        }
    }
}
