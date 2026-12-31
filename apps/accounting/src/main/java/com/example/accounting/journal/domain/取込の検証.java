package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.Service;

/**
 * 取込の検証。
 * ファイル全体を確かめ、伝票番号ごとに仕訳の内容にまとめる（US-13、データモデル 5.6.1）。
 */
@Service
public final class 取込の検証 {

    private final 取込の行の読み取り 読み取り;

    /** 期間の確認は、記帳できない起票日なら理由を持つ例外を投げる。 */
    public 取込の検証(明細の科目の確認 科目の確認, Consumer<起票日> 期間の確認) {
        this.読み取り = new 取込の行の読み取り(科目の確認, 期間の確認);
    }

    public 取込の検証結果 検証する(取込ファイル ファイル) {
        List<取込の誤り> 誤り = new ArrayList<>();
        Map<String, List<取込の明細>> 伝票ごと = new LinkedHashMap<>();
        Map<String, Integer> 誤りのある伝票 = new LinkedHashMap<>();
        for (取込の行 行 : ファイル.行().値()) {
            try {
                取込の明細 明細 = 読み取り.読む(行);
                伝票ごと.computeIfAbsent(明細.伝票番号(), _ -> new ArrayList<>()).add(明細);
            } catch (業務ルール違反 e) {
                誤り.add(new 取込の誤り(行.番号(), e.getMessage()));
                誤りのある伝票.put(行.欄の値(0), 行.番号());
            }
        }
        // 行に誤りのある伝票は、残りの行だけでまとめると、別の理由が出るので確かめない。
        伝票ごと.keySet().removeAll(誤りのある伝票.keySet());
        List<取込の伝票> 伝票 = 伝票ごと.entrySet().stream()
                .flatMap(一つ -> まとめる(一つ.getKey(), 一つ.getValue(), 誤り).stream()).toList();
        誤り.sort(Comparator.comparingInt(取込の誤り::行));
        return new 取込の検証結果(new 取込の伝票一覧(伝票), new 取込の誤り一覧(誤り));
    }

    private static Optional<取込の伝票> まとめる(String 伝票番号, List<取込の明細> 明細, List<取込の誤り> 誤り) {
        取込の明細 先頭 = 明細.get(0);
        Optional<取込の明細> 日付の違う行 = 明細.stream().filter(一つ -> !一つ.起票日().equals(先頭.起票日())).findFirst();
        if (日付の違う行.isPresent()) {
            誤り.add(new 取込の誤り(日付の違う行.get().行(), "伝票 %s の起票日がそろっていません。".formatted(伝票番号)));
            return Optional.empty();
        }
        try {
            return Optional.of(new 取込の伝票(伝票番号, 内容(伝票番号, 明細)));
        } catch (業務ルール違反 e) {
            誤り.add(new 取込の誤り(先頭.行(), e.getMessage()));
            return Optional.empty();
        }
    }

    private static 仕訳の内容 内容(String 伝票番号, List<取込の明細> 明細) {
        仕訳明細の集まり 行 = new 仕訳明細の集まり(IntStream.range(0, 明細.size())
                .mapToObj(位置 -> 仕訳明細.片側(new 行番号(位置 + 1), 明細.get(位置).明細())).toList());
        if (明細.stream().map(一つ -> 一つ.明細().側()).collect(Collectors.toSet()).size() < 貸借区分.values().length) {
            throw new 業務ルール違反("伝票 %s は、借方と貸方の行が 1 件ずつ以上要ります。".formatted(伝票番号));
        }
        if (!行.借方の合計().equals(行.貸方の合計())) {
            throw new 業務ルール違反("伝票 %s の借方と貸方の合計が一致しません（借方 %,d、貸方 %,d）。".formatted(伝票番号,
                    行.借方の合計().値().toBigInteger(), 行.貸方の合計().値().toBigInteger()));
        }
        取込の明細 先頭 = 明細.get(0);
        return new 仕訳の内容(new 起票日(先頭.起票日()), new 摘要(先頭.摘要()), 行);
    }
}
