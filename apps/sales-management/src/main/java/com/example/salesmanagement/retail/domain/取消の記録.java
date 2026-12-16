package com.example.salesmanagement.retail.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取り消した事実。誰がいつ、どの販売を、なぜ。 */
@ValueObject
public record 取消の記録(long 販売ID, 販売の取消 内容, LocalDateTime 取消日時, String 取消者コード) {
}
