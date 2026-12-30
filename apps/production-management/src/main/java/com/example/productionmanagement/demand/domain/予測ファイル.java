package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.shared.CSVの列;
import com.example.productionmanagement.shared.CSVの文;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 顧客の販売予測ファイル。仮の形式は、見出し「顧客側製品コード,対象月,数量」を持つ CSV で、対象月は 2027-04 の形。
 */
@ValueObject
public record 予測ファイル(String 名前, 予測の行一覧 行) {

    public static final String 見出し = "顧客側製品コード,対象月,数量";

    private static final int 行数の上限 = 1_000;
    private static final int 名前の上限 = 200;
    private static final int 列の数 = 3;

    public static 予測ファイル 読む(String 名前, byte[] 内容) {
        CSVの文 読んだ文 = CSVの文.読む(内容);
        if (!読んだ文.見出しが(見出し)) {
            throw new 業務ルール違反("1 行目には、見出し「" + 見出し + "」が必要です");
        }
        List<String> 文 = 読んだ文.行();
        if (文.size() == 1 || 文.size() > 行数の上限 + 1) {
            throw new 業務ルール違反("明細は、1〜1,000 行にしてください");
        }
        return new 予測ファイル(名前.substring(Math.max(0, 名前.length() - 名前の上限)),
                new 予測の行一覧(IntStream.range(1, 文.size()).mapToObj(位置 -> 行にする(位置 + 1, 文.get(位置))).toList()));
    }

    private static 予測の行 行にする(int 行番号, String 文) {
        CSVの列 列 = CSVの文.列(文);
        if (列.数が違う(列の数)) {
            return new 予測の行(行番号, 文.strip(), "", "");
        }
        return new 予測の行(行番号, 列.番目(0), 列.番目(1), 列.番目(2));
    }
}
