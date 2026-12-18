package com.example.salesmanagement.sales.domain;

import java.math.BigDecimal;
import java.util.Objects;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 紐づけ率を前の期間と比べた結果（US-21）。比べられた（差）か、比べられない（理由）かの、どちらか 1 つ。
 * 増減と理由を別々に持たないので、「増減がないのに理由もない」ような取り違えを作れない。
 */
@ValueObject
public sealed interface 比べた結果 {

    /** 比べられた。差は、丸めた率（小数第 1 位）の差（ポイント）。 */
    record 比べられた(BigDecimal 差) implements 比べた結果 {
        public 比べられた {
            Objects.requireNonNull(差);
        }
    }

    /** 比べられない。理由は、どちらの期間の率が出せないか。 */
    record 比べられない(比べられない理由 理由) implements 比べた結果 {
        public 比べられない {
            Objects.requireNonNull(理由);
        }
    }
}
