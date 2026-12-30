package com.example.productionmanagement.quality.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 製品と原因ごとに合わせた不良の数と、記録した内容。 */
@ValueObject
public record 不良の傾向(不良の分類 分類, int 数量, String 内容) {
}
