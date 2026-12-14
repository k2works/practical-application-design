package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.販路;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販路ごとの単価と適用開始日。
 */
@ValueObject
public record 販路別販売条件(販路 販路, 単価 単価, LocalDate 適用開始日) {
}
