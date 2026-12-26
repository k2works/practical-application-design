package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの受注に登録する行。同じ製品と納品指定日の行は、1 つにまとめる。 */
@ValueObject
public record 明細の内容一覧(List<明細の内容> 値) {

    public static final int 行数の上限 = 50;

    public 明細の内容一覧 {
        値 = List.copyOf(値);
        if (値.isEmpty() || 値.size() > 行数の上限) {
            throw new 業務ルール違反("明細は、1〜" + 行数の上限 + " 行で入力してください");
        }
        List<明細の内容> 行 = 値;
        IntStream.range(0, 行.size()).filter(番目 -> 前の行にある(行, 番目)).findFirst().ifPresent(番目 -> {
            throw new 業務ルール違反(行の名前(番目 + 1) + "同じ製品と納品指定日の明細があります。1 行にまとめてください");
        });
    }

    /** 1 行分の処理をする。誤りがあれば、何行目かを添える。 */
    public static <T> T 行を確かめる(int 行番号, Supplier<T> 処理) {
        try {
            return 処理.get();
        } catch (業務ルール違反 違反) {
            throw (業務ルール違反) new 業務ルール違反(行の名前(行番号) + 違反.getMessage()).initCause(違反);
        }
    }

    private static boolean 前の行にある(List<明細の内容> 行, int 番目) {
        return 行.subList(0, 番目).stream().anyMatch(行.get(番目)::同じ製品と納期);
    }

    private static String 行の名前(int 行番号) {
        return 行番号 + " 行目：";
    }
}
