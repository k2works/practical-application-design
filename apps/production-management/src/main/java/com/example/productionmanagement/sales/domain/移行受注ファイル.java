package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.shared.CSVの列;
import com.example.productionmanagement.shared.CSVの文;
import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** 移行する受注残の CSV を、行に読み替えた結果。 */
@ValueObject
public record 移行受注ファイル(移行受注の行一覧 行, 行の誤り一覧 誤り) {

    public static final String 見出し = "顧客コード,納品先番号,製品コード,数量,受注日,納期";

    private static final int 列の数 = 6;
    private static final int 行数の上限 = 2000;
    private static final Pattern 番号の形 = Pattern.compile("[1-9]\\d{0,3}");

    public static 移行受注ファイル 読む(byte[] ファイル, LocalDate 今日) {
        CSVの文 文 = CSVの文.読む(ファイル);
        if (!文.見出しが(見出し)) {
            throw new 業務ルール違反("1 行目には、見出し「" + 見出し + "」が必要です");
        }
        if (文.行().size() == 1 || 文.行().size() > 行数の上限 + 1) {
            throw new 業務ルール違反("受注残は、1〜" + 行数の上限 + " 行にしてください");
        }
        Set<List<Object>> ファイルの中 = new HashSet<>();
        List<移行受注の行> 行 = new ArrayList<>();
        List<行の誤り> 誤り = new ArrayList<>();
        for (int 位置 = 1; 位置 < 文.行().size(); 位置++) {
            try {
                行.add(確かめる(位置 + 1, 文.行().get(位置), 今日, ファイルの中));
            } catch (業務ルール違反 違反) {
                誤り.add(new 行の誤り(位置 + 1, 文.行().get(位置), 違反.getMessage()));
            }
        }
        return new 移行受注ファイル(new 移行受注の行一覧(行), new 行の誤り一覧(誤り));
    }

    private static 移行受注の行 確かめる(int 行番号, String 文字, LocalDate 今日, Set<List<Object>> ファイルの中) {
        移行受注の行 一行 = 読み替える(行番号, CSVの文.列(文字), 今日);
        if (!ファイルの中.add(List.of(一行.宛先().顧客(), 一行.製品(), 一行.納期()))) {
            throw new 業務ルール違反("顧客、製品、納期が同じ行があります。1 行にまとめてください");
        }
        return 一行;
    }

    private static 移行受注の行 読み替える(int 行番号, CSVの列 列, LocalDate 今日) {
        if (列.数が違う(列の数)) {
            throw new 業務ルール違反("列は、" + 見出し + " の 6 つにしてください");
        }
        if (!番号の形.matcher(列.番目(1)).matches()) {
            throw new 業務ルール違反("納品先番号は、整数にしてください");
        }
        LocalDate 受注日 = new 入力の文字列("受注日", 列.番目(4)).日付();
        LocalDate 納期 = new 入力の文字列("納期", 列.番目(5)).日付();
        if (受注日.isAfter(今日) || 納期.isBefore(受注日)) {
            throw new 業務ルール違反("受注日は今日まで、納期は受注日以降にしてください");
        }
        return new 移行受注の行(行番号, new 移行受注の宛先(new 顧客コード(列.番目(0)), Integer.parseInt(列.番目(1)), 受注日),
                new 製品コード(列.番目(2)), 受注数量.読む(列.番目(3)), 納期);
    }
}
