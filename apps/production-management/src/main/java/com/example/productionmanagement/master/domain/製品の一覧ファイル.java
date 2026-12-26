package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.CSVの列;
import com.example.productionmanagement.shared.CSVの文;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/** 一括登録する製品の CSV を確かめた結果。誤りが 1 行でもあれば、登録しない。 */
@ValueObject
public record 製品の一覧ファイル(製品の内容一覧 内容, 製品の取込の誤り一覧 誤り) {

    public static final String 見出し = "製品名,製品区分,材質,価格帯";

    private static final int 列の数 = 4;
    private static final int 行数の上限 = 1000;

    /** 既にある製品と同じ名前の行は、二重の取込を防ぐために断る。 */
    public static 製品の一覧ファイル 読む(byte[] ファイル, 製品一覧 既存) {
        CSVの文 文 = CSVの文.読む(ファイル);
        if (!文.見出しが(見出し)) {
            throw new 業務ルール違反("1 行目には、見出し「" + 見出し + "」が必要です");
        }
        if (文.行().size() == 1 || 文.行().size() > 行数の上限 + 1) {
            throw new 業務ルール違反("製品は、1〜" + 行数の上限 + " 行にしてください");
        }
        Set<String> 使った名前 = 既存.値().stream().map(製品 -> 製品.内容().名称().値())
                .collect(Collectors.toCollection(HashSet::new));
        List<製品の内容> 内容 = new ArrayList<>();
        List<製品の取込の誤り> 誤り = new ArrayList<>();
        for (int 位置 = 1; 位置 < 文.行().size(); 位置++) {
            try {
                内容.add(読み替える(CSVの文.列(文.行().get(位置)), 使った名前));
            } catch (業務ルール違反 違反) {
                誤り.add(new 製品の取込の誤り(位置 + 1, 違反.getMessage()));
            }
        }
        return new 製品の一覧ファイル(new 製品の内容一覧(内容), new 製品の取込の誤り一覧(誤り));
    }

    public boolean 登録できる() {
        return 誤り.値().isEmpty();
    }

    private static 製品の内容 読み替える(CSVの列 列, Set<String> 使った名前) {
        if (列.数が違う(列の数)) {
            throw new 業務ルール違反("列は、" + 見出し + " の 4 つにしてください");
        }
        製品の内容 内容 = new 製品の内容(
                new 製品名(列.番目(0)), 製品区分.選ぶ(列.番目(1)), new 材質(列.番目(2)), new 価格帯(列.番目(3)));
        if (!使った名前.add(内容.名称().値())) {
            throw new 業務ルール違反("同じ名前の製品が、登録済みかファイルの中にあります");
        }
        return 内容;
    }
}
