package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売した日の単価と税。
 */
@ValueObject
public record 値付け(単価 単価, 税区分 税区分, BigDecimal 税率, 円未満の丸め方 丸め方) {
}
