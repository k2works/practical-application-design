package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.発注方式;
import com.example.productionmanagement.master.domain.納品先;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 受注。明細を 1 つ以上持つ。 */
@AggregateRoot
public record 受注(@Identity 受注番号 番号, 顧客コード 顧客コード, LocalDate 受注日, 発注方式 発注方式, 受注明細一覧 明細) {

    /** 月次依頼を、1 明細の受注として登録する。 */
    public static 受注 登録する(受注番号 番号, 顧客 顧客, LocalDate 受注日, 受注の内容 内容) {
        納品先 納品先 = 顧客.既定の納品先();
        if (!納品先.決まっている()) {
            throw new 業務ルール違反("この顧客には、既定の納品先が登録されていません");
        }
        受注明細 一行目 = new 受注明細(new 受注明細番号(番号, 1), 内容.製品コード(), 内容.数量(),
                内容.納品指定日().納期にする(受注日), 納品先.番号(), 受注明細状態.受注済);
        return new 受注(番号, 顧客.コード(), 受注日, 顧客.内容().方式(), new 受注明細一覧(List.of(一行目)));
    }
}
