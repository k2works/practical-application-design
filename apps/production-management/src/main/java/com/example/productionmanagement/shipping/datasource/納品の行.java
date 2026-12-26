package com.example.productionmanagement.shipping.datasource;

import com.example.productionmanagement.shipping.domain.出荷番号;
import java.time.LocalDate;

/** 納品した出荷の行。 */
public record 納品の行(String 出荷番号, LocalDate 出荷日, LocalDate 納品日, String 納品要求ID) {
}
