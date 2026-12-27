package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.CSVの列;
import com.example.productionmanagement.shared.CSVの文;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** 移行する在庫の CSV を確かめた結果。誤りが 1 行でもあれば、登録しない。 */
@ValueObject
public record 移行在庫ファイル(移行在庫一覧 内容, 移行の誤り一覧 誤り) {

    public static final String 見出し = "製品コード,数量";

    private static final int 列の数 = 2;
    private static final int 行数の上限 = 2000;
    private static final Pattern 数量の形 = Pattern.compile("[1-9]\\d{0,5}");

    public static 移行在庫ファイル 読む(byte[] ファイル, 移行先 移行先) {
        CSVの文 文 = CSVの文.読む(ファイル);
        if (!文.見出しが(見出し)) {
            throw new 業務ルール違反("1 行目には、見出し「" + 見出し + "」が必要です");
        }
        if (文.行().size() == 1 || 文.行().size() > 行数の上限 + 1) {
            throw new 業務ルール違反("在庫は、1〜" + 行数の上限 + " 行にしてください");
        }
        Set<製品コード> ファイルの中 = new HashSet<>();
        List<移行在庫> 内容 = new ArrayList<>();
        List<移行の誤り> 誤り = new ArrayList<>();
        for (int 位置 = 1; 位置 < 文.行().size(); 位置++) {
            try {
                内容.add(確かめる(文.行().get(位置), 移行先, ファイルの中));
            } catch (業務ルール違反 違反) {
                誤り.add(new 移行の誤り(位置 + 1, 違反.getMessage()));
            }
        }
        return new 移行在庫ファイル(new 移行在庫一覧(内容), new 移行の誤り一覧(誤り));
    }

    public boolean 登録できる() {
        return 誤り.値().isEmpty();
    }

    private static 移行在庫 確かめる(String 一行, 移行先 移行先, Set<製品コード> ファイルの中) {
        移行在庫 一件 = 読み替える(CSVの文.列(一行));
        移行先.確かめる(一件.製品());
        if (!ファイルの中.add(一件.製品())) {
            throw new 業務ルール違反("同じ製品が、ファイルの中にあります");
        }
        return 一件;
    }

    private static 移行在庫 読み替える(CSVの列 列) {
        if (列.数が違う(列の数)) {
            throw new 業務ルール違反("列は、" + 見出し + " の 2 つにしてください");
        }
        if (!数量の形.matcher(列.番目(1)).matches()) {
            throw new 業務ルール違反("数量は、1〜999999 の整数にしてください");
        }
        return new 移行在庫(new 製品コード(列.番目(0)), Integer.parseInt(列.番目(1)));
    }
}
