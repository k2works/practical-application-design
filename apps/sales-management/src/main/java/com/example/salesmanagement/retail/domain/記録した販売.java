package com.example.salesmanagement.retail.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 記録した店頭販売の、番号と内容と金額。
 */
@ValueObject
public record 記録した販売(店頭販売番号 番号, 下書き 内容, 販売の金額 金額) {

    /** 同じ確定要求が再び届いたときの答え。内容が同じなら、記録した販売そのものを返す。 */
    public 記録した販売 再送に応える(下書き 再送の内容) {
        if (!内容.equals(再送の内容)) {
            throw new 確定要求の内容違い(番号);
        }
        return this;
    }
}
