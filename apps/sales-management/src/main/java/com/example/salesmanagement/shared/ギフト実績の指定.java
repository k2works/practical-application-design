package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 案内の対象を絞るときの、ギフト送付実績の指定。ギフトセットを買った実績の有無で数える（IT10 Q26）。 */
@ValueObject
public enum ギフト実績の指定 {
    問わない,
    あり,
    なし;

    /** 画面の文字から区分に戻す。空や未知の値は、問わない。 */
    public static ギフト実績の指定 から(String 文字) {
        for (ギフト実績の指定 指定 : values()) {
            if (指定.name().equals(文字)) {
                return 指定;
            }
        }
        return 問わない;
    }
}
