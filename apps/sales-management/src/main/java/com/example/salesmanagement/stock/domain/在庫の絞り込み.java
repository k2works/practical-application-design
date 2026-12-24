package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 在庫照会の絞り込み。温度帯・在庫区分・商品・保管場所・残日数（以内）。空（null）の条件は、絞らない。条件は AND で組み合わせる。
 */
@ValueObject
public record 在庫の絞り込み(
        温度帯 温度帯の条件, 在庫区分 区分の条件, 商品コード 商品の条件, 保管場所 場所の条件, Integer 残日数の条件) {

    public 在庫の絞り込み {
        if (残日数の条件 != null && 残日数の条件 < 0) {
            throw new 業務ルール違反("残日数は 0 以上で入力してください");
        }
    }

    public static 在庫の絞り込み なし() {
        return new 在庫の絞り込み(null, null, null, null, null);
    }

    public Optional<温度帯> 温度帯() {
        return Optional.ofNullable(温度帯の条件);
    }

    public Optional<在庫区分> 区分() {
        return Optional.ofNullable(区分の条件);
    }

    public Optional<商品コード> 商品() {
        return Optional.ofNullable(商品の条件);
    }

    public Optional<保管場所> 場所() {
        return Optional.ofNullable(場所の条件);
    }

    public Optional<Integer> 残日数以内() {
        return Optional.ofNullable(残日数の条件);
    }

    /** 残日数の条件を、期限の上限の日付にする（期限がこの日以前のロットが対象。期限切れも含む）。 */
    public Optional<LocalDate> 期限の上限(LocalDate 今日) {
        return Optional.ofNullable(残日数の条件).map(今日::plusDays);
    }
}
