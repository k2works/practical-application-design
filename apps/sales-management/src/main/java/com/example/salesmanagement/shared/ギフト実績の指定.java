package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 案内の対象を絞るときの、ギフト送付実績の指定。ギフトセットを買った実績の有無で数える（IT10 Q26）。 */
@ValueObject
public enum ギフト実績の指定 {
    問わない,
    あり,
    なし
}
