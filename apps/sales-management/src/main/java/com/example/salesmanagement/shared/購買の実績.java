package com.example.salesmanagement.shared;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 条件に合った顧客の、購買の実績。最終購入日と来店回数は、取り消していない販売だけで数える。
 * 来店回数は購買のある日の数で、同じ日の複数の販売は 1 回（IT10 Q27）。案内の一覧で、除外を判断する材料にする。
 */
@ValueObject
public record 購買の実績(顧客番号 顧客番号, LocalDate 最終購入日, int 来店回数) {
}
