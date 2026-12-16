package com.example.salesmanagement.retail.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取り消そうとしている販売。取消済みかは、取消の行の有無から導く。 */
@ValueObject
public record 取消の対象(long 販売ID, LocalDate 販売日, boolean 取消済み) {
}
