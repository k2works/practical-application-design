package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.販売単位;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売した時点の商品。名称は、後で変わっても記録のままにする。
 */
@ValueObject
public record 販売する品(商品コード 商品コード, String 名称, 販売単位 販売単位) {
}
