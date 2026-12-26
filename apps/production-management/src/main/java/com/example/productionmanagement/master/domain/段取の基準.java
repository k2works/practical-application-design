package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 段取のある工程が持つ、使用金型と標準段取時間。決めていない項目は null。 */
@ValueObject
public record 段取の基準(金型コード 使用金型, 標準段取時間 標準時間) {

    public static final 段取の基準 なし = new 段取の基準(null, null);
}
