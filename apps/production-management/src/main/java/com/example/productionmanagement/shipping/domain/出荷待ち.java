package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.inventory.domain.引当の残り一覧;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷の指示を待っている、引当済の受注明細。 */
@ValueObject
public record 出荷待ち(受注明細番号 受注明細, 製品コード 製品, int 数量, LocalDate 納期, 届け先 届け先) {

    /** 納期に間に合う、最後の出荷日。 */
    public LocalDate 出荷の期限() {
        return 届け先.リードタイム().出荷の期限(納期);
    }

    /** 期限を過ぎていれば、今日にする。 */
    public LocalDate 出荷日の既定(LocalDate 今日) {
        return 出荷の期限().isBefore(今日) ? 今日 : 出荷の期限();
    }

    public 出荷 指示する(指示の内容 内容, 引当の残り一覧 引当, 出荷の証 証) {
        LocalDate 出荷日 = 内容.出荷予定日();
        if (出荷日.isBefore(証.指示日())) {
            throw new 業務ルール違反("出荷日には、今日以降の日付を入力してください");
        }
        if (出荷日.isAfter(出荷の期限()) && !内容.遅れを承知()) {
            throw new 納期遅れ("出荷日 %s に納品リードタイム %d 日を足すと %s になり、納期 %s を過ぎます".formatted(
                    出荷日, 届け先.リードタイム().日数(), 届け先.リードタイム().届く日(出荷日), 納期));
        }
        return new 出荷(証.番号(), 受注明細, 出荷日, 内容.要求(), 出荷明細一覧.作る(引当), 出荷状態.出荷指示);
    }
}
