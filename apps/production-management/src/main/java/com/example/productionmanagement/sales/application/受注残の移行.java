package com.example.productionmanagement.sales.application;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.顧客一覧;
import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.受注の内容;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.明細の内容一覧;
import com.example.productionmanagement.sales.domain.移行受注の宛先;
import com.example.productionmanagement.sales.domain.移行受注の行;
import com.example.productionmanagement.sales.domain.移行受注ファイル;
import com.example.productionmanagement.sales.domain.行の誤り;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 導入の時点の受注残を、CSV でまとめて受注にする（運用設計 9.1）。 */
@Service
public class 受注残の移行 {

    private final 受注リポジトリ 受注の保管庫;
    private final 移行の照合先 照合先;
    private final 監査の記録 監査;
    private final Clock 時計;

    public 受注残の移行(受注リポジトリ 受注の保管庫, 移行の照合先 照合先, 監査の記録 監査, Clock 時計) {
        this.受注の保管庫 = 受注の保管庫;
        this.照合先 = 照合先;
        this.監査 = 監査;
        this.時計 = 時計;
    }

    /** 誤りがあれば 1 件も登録せず、行ごとの理由を返す。 */
    @Transactional
    public 受注残の移行の結果 登録する(byte[] ファイル) {
        LocalDate 今日 = LocalDate.now(時計);
        移行受注ファイル 読んだ結果 = 移行受注ファイル.読む(ファイル, 今日);
        List<行の誤り> 誤り = new ArrayList<>(読んだ結果.誤り().値());
        List<受注> 受注一覧 = 受注にする(読んだ結果.行().値(), 今日, 誤り);
        if (!誤り.isEmpty()) {
            return new 受注残の移行の結果(0, 0, 誤り);
        }
        受注一覧.forEach(受注の保管庫::登録する);
        監査.確定した(new 監査の対象("受注データ", "移行"), "受注 %d 件".formatted(受注一覧.size()));
        return new 受注残の移行の結果(受注一覧.size(), 読んだ結果.行().数量の合計(), 誤り);
    }

    /** 番号を先に取るので、同じファイルを同時に送っても順に進み、後の方は重複として断る。 */
    private List<受注> 受注にする(List<移行受注の行> 行, LocalDate 今日, List<行の誤り> 誤り) {
        顧客一覧 顧客 = 照合先.顧客();
        Set<製品コード> 製品 = 照合先.製品();
        List<受注> 受注一覧 = new ArrayList<>();
        まとめる(行).forEach(まとまり -> {
            移行受注の宛先 宛先 = まとまり.getFirst().宛先();
            try {
                まとまり.stream().filter(一行 -> !製品.contains(一行.製品())).forEach(一行 -> 誤り.add(
                        new 行の誤り(一行.行番号(), 一行.製品().値(), "登録されていない製品コードです")));
                明細の内容一覧 明細 = new 明細の内容一覧(まとまり.stream().map(移行受注の行::明細).toList());
                受注一覧.add(受注.登録する(受注の保管庫.受注番号を採番する(今日), 顧客.選ぶ(宛先.顧客()), 宛先.受注日(),
                        new 受注の内容(宛先.納品先番号(), 明細)));
                if (!受注の保管庫.似た受注明細(宛先.顧客(), 明細).値().isEmpty()) {
                    誤り.add(new 行の誤り(まとまり.getFirst().行番号(), 宛先.顧客().値(),
                            "同じ顧客、製品、納期の受注が、すでにあります"));
                }
            } catch (業務ルール違反 違反) {
                誤り.add(new 行の誤り(まとまり.getFirst().行番号(), 宛先.顧客().値(), 違反.getMessage()));
            }
        });
        return 受注一覧;
    }

    /** 同じ顧客、納品先、受注日の行を 1 つの受注にする。明細の上限を超える分は、次の受注にする。 */
    private static List<List<移行受注の行>> まとめる(List<移行受注の行> 行) {
        return 行.stream()
                .collect(Collectors.groupingBy(移行受注の行::宛先, LinkedHashMap::new, Collectors.toList()))
                .values().stream()
                .flatMap(同じ宛先 -> IntStream.iterate(0, 始め -> 始め < 同じ宛先.size(), 始め -> 始め + 明細の内容一覧.行数の上限)
                        .mapToObj(始め -> 同じ宛先.subList(始め, Math.min(始め + 明細の内容一覧.行数の上限, 同じ宛先.size()))))
                .toList();
    }
}
