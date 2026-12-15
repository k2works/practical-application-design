package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.販路;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 商品。区分と販売単位は、登録したあとで変えない。商品は削除せず、販売終了日で終わりを表す（US-03）。
 * 販売終了日までは店頭で売れ、翌日から売れない。
 */
@AggregateRoot
public record 商品(
        @Identity 商品コード 商品コード, 商品の内容 内容, 販売条件の履歴 販売条件, LocalDate 販売終了日) {

    /** 販売終了日のない商品として作る。 */
    public 商品(商品コード 商品コード, 商品の内容 内容, 販売条件の履歴 販売条件) {
        this(商品コード, 内容, 販売条件, null);
    }

    /** 店頭で売る内容。その日に販売できなければ無い。 */
    public Optional<店頭の商品> 店頭の商品(LocalDate 指定日) {
        税の扱い 税 = 内容.税();
        return 店頭の単価(指定日).map(単価 -> new 店頭の商品(
                商品コード, 内容.名称().名称(), 内容.扱い().販売単位(), 単価, 税.税区分(), 税.税率区分(), 税.丸め方()));
    }

    /** 店頭で売る単価。販売終了日の翌日以降や、有効な価格がなければ、その日は販売できない。 */
    public Optional<単価> 店頭の単価(LocalDate 指定日) {
        if (販売終了日 != null && 指定日.isAfter(販売終了日)) {
            return Optional.empty();
        }
        return 販売条件.有効な単価(販路.直営小売, 指定日);
    }

    /** 名称・読み・規格・原価・温度帯を更新する。区分と販売単位は変えない。温度帯は区分と整合するものだけ。 */
    public 商品 更新する(商品名 新しい名称, 規格と原価 新しい規格と原価, 温度帯 新しい温度帯) {
        取扱区分 扱い = new 取扱区分(内容.扱い().区分(), 内容.扱い().販売単位(), 新しい温度帯);
        return new 商品(商品コード, new 商品の内容(新しい名称, 扱い, 内容.税(), 新しい規格と原価), 販売条件, 販売終了日);
    }

    /** 販売終了日を設定する。過去の日付は設定できない。終了日の翌日から店頭で売れない。 */
    public 商品 販売終了にする(LocalDate 終了日, LocalDate 今日) {
        if (終了日.isBefore(今日)) {
            throw new 業務ルール違反("過去の日付は販売終了日にできません。今日以降の日付にしてください");
        }
        return new 商品(商品コード, 内容, 販売条件, 終了日);
    }
}
