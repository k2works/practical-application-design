package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 売上の発生元になった伝票。種別と、その種別の業務の番号（店頭販売番号など）で持つ（ADR-016）。
 * 内部の連番は、種別ごとに表が違うので使わない。赤伝が打ち消す元の売上の番号（元伝票番号）とは別の値。
 */
@ValueObject
public record 発生元の伝票(発生元の伝票種別 種別, String 番号) {

    public 発生元の伝票 {
        if (種別 == null || 番号 == null || 番号.isBlank()) {
            throw new IllegalArgumentException("発生元の伝票には、種別と番号が要ります");
        }
    }

    public static 発生元の伝票 店頭販売(String 店頭販売番号) {
        return new 発生元の伝票(発生元の伝票種別.店頭販売, 店頭販売番号);
    }
}
