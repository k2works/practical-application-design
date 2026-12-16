package com.example.salesmanagement.retail.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 記録した店頭販売の、番号と内容と金額。
 */
@ValueObject
public record 記録した販売(店頭販売番号 番号, 下書き 内容, 会計の付帯 付帯, 販売の金額 金額) {

    /** 匿名で、支払手段も選ばなかった販売。 */
    public 記録した販売(店頭販売番号 番号, 下書き 内容, 販売の金額 金額) {
        this(番号, 内容, 会計の付帯.なし, 金額);
    }

    /** 同じ確定要求が再び届いたときの答え。内容が同じなら、記録した販売そのものを返す。 */
    public 記録した販売 再送に応える(下書き 再送の内容, 会計の付帯 再送の付帯) {
        if (!内容.equals(再送の内容) || !付帯.equals(再送の付帯)) {
            throw new 確定要求の内容違い(番号);
        }
        return this;
    }
}
