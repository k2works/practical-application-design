package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.proposal.domain.反応の件数;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 企画から登録した商品の販売反応（US-29）。販売開始から終了までの、販路別の販売と、週ごとの推移と、提案への反応の件数。
 * 売上と提案から導き、保存しない。売れていなければ、販路別と週次は空で、開始と終了は同じ日になる。
 * 販売開始が上限（366 日）より前で、開始を指定しなかったときは、直近の上限の日数に切り詰め、そのことを示す。
 */
@ValueObject
public record 販売反応(LocalDate 開始, LocalDate 終了, 販路別の販売 販路別, 週次の販売 週次, 反応の件数 反応,
        boolean 直近に切り詰めた) {

    public static 販売反応 まだ売れていない(LocalDate 日, 反応の件数 反応) {
        return new 販売反応(日, 日, new 販路別の販売(List.of()), new 週次の販売(List.of()), 反応, false);
    }

    public boolean 売れている() {
        return !販路別.空();
    }

    public BigDecimal 合計数量() {
        return 販路別.合計数量();
    }

    public long 合計金額() {
        return 販路別.合計金額();
    }
}
