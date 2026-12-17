package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間の、顧客に紐づいた販売の割合（紐づけ率）と、前の期間の紐づけと、顧客別の購入実績の上位（US-21）。
 * 上位に入らなかった顧客の集計（11 位以下）も持つ。同じ時点で読んだ値。
 * 前の期間の取り方は、売上の集計と同じ（{@link 集計期間#前の期間()}）。
 */
@ValueObject
public record 顧客の購入状況(
        顧客紐づけの実績 紐づけ, 顧客紐づけの実績 前期の紐づけ, 顧客別の購入実績の一覧 上位, 十一位以下の集計 十一位以下) {

    /** 紐づけ率の、前の期間との増減。 */
    public 紐づけ率の増減 増減() {
        return new 紐づけ率の増減(紐づけ, 前期の紐づけ);
    }
}
