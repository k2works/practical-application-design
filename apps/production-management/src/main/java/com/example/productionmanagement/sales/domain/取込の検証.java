package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の対応;
import com.example.productionmanagement.master.domain.製品の対応一覧;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.顧客側製品コード;
import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 発注ファイルの全行を確かめた結果。誤りが 1 行でもあれば、取り込めない。 */
@ValueObject
public record 取込の検証(取込の明細一覧 明細, 行の誤り一覧 誤り) {

    /** 読み替えと検査に使う、顧客の製品の対応と、自社の製品。 */
    public record 照合先(製品の対応一覧 対応, 製品一覧 製品, LocalDate 今日) {
    }

    public static 取込の検証 確かめる(発注ファイル ファイル, 照合先 先) {
        List<取込の明細> 明細 = new ArrayList<>();
        List<行の誤り> 誤り = new ArrayList<>();
        Set<String> 出たコード = new HashSet<>();
        for (取込の行 行 : ファイル.行().値()) {
            try {
                取込の明細 一つ = 読み替える(行, 先);
                確かめる(一つ, 明細, 出たコード);
                明細.add(一つ);
            } catch (業務ルール違反 違反) {
                誤り.add(new 行の誤り(行.行番号(), 内容(行), 違反.getMessage()));
            }
        }
        return new 取込の検証(new 取込の明細一覧(明細), new 行の誤り一覧(誤り));
    }

    public boolean 取り込める() {
        return 誤り.値().isEmpty();
    }

    private static void 確かめる(取込の明細 一つ, List<取込の明細> 前の明細, Set<String> 出たコード) {
        if (!出たコード.add(一つ.コード().値())) {
            throw new 業務ルール違反("同じ製品コードの行があります");
        }
        if (!前の明細.isEmpty() && !前の明細.getFirst().発注日().equals(一つ.発注日())) {
            throw new 業務ルール違反("発注日がほかの行と違います");
        }
    }

    private static 取込の明細 読み替える(取込の行 行, 照合先 先) {
        顧客側製品コード コード = 顧客側製品コード.新しく付ける(行.顧客側製品コード());
        製品 製品 = 先.対応().値().stream()
                .filter(対応 -> 対応.顧客側().equals(コード))
                .findFirst()
                .map(製品の対応::製品)
                .flatMap(先.製品().使える製品()::探す)
                .orElseThrow(() -> new 業務ルール違反("製品の対応がないか、製品が無効です"));
        受注数量 数量 = 受注数量.読む(行.数量());
        LocalDate 発注日 = new 入力の文字列("発注日", 行.発注日().replace('/', '-')).日付();
        if (発注日.isAfter(先.今日())) {
            throw new 業務ルール違反("発注日には、今日までの日付を入力してください");
        }
        return new 取込の明細(行.行番号(), コード, 製品.コード(), 製品.内容().名称().値(), 数量, 発注日);
    }

    private static String 内容(取込の行 行) {
        return String.join(",", Stream.of(行.顧客側製品コード(), 行.数量(), 行.発注日()).toList());
    }
}
