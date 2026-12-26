package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.発注方式;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 受注。明細を 1 つ以上持つ。 */
@AggregateRoot
public record 受注(@Identity 受注番号 番号, 顧客コード 顧客コード, LocalDate 受注日, 発注方式 発注方式, 受注明細一覧 明細) {

    /** 月次依頼を、受注として登録する。 */
    public static 受注 登録する(受注番号 番号, 顧客 顧客, LocalDate 受注日, 受注の内容 内容) {
        if (顧客.納品先().探す(内容.納品先番号()).isEmpty()) {
            throw new 業務ルール違反("納品先を選んでください");
        }
        List<明細の内容> 行 = 内容.明細().値();
        return new 受注(番号, 顧客.コード(), 受注日, 顧客.内容().方式(), new 受注明細一覧(
                IntStream.rangeClosed(1, 行.size()).mapToObj(行番号 -> 明細の内容一覧.行を確かめる(行番号,
                        () -> 明細を作る(new 受注明細番号(番号, 行番号), 行.get(行番号 - 1), 受注日, 内容.納品先番号())))
                        .toList()));
    }

    /** 発注ファイルの行を、受注にする。納期は発注日に顧客の納期日数を足し、既定の納品先に届ける。 */
    public static 受注 取り込む(受注番号 番号, 顧客 顧客, LocalDate 受注日, 取込の明細一覧 明細) {
        int 日数 = 顧客.内容().納期().納期日数().値();
        int 納品先番号 = 顧客.既定の納品先().番号();
        return new 受注(番号, 顧客.コード(), 受注日, 顧客.内容().方式(), new 受注明細一覧(
                IntStream.rangeClosed(1, 明細.値().size()).mapToObj(行番号 -> {
                    取込の明細 行 = 明細.値().get(行番号 - 1);
                    return new 受注明細(new 受注明細番号(番号, 行番号), 行.製品(), 行.数量(),
                            行.発注日().plusDays(日数), 納品先番号, 受注明細状態.受注済, 0);
                }).toList()));
    }

    private static 受注明細 明細を作る(受注明細番号 番号, 明細の内容 行, LocalDate 受注日, int 納品先番号) {
        return new 受注明細(番号, 行.製品コード(), 行.数量(), 行.納品指定日().納期にする(受注日), 納品先番号,
                受注明細状態.受注済, 0);
    }
}
