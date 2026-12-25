package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 採用した企画を商品として登録する窓口（US-28）。商品の登録は product が持つので、商品企画が知るのはこの口だけ。
 * 登録は、既存の商品登録と同じ規則（商品区分に合わない販売単位や温度帯は断る）で行う。
 */
@Service
@FunctionalInterface
public interface 企画の商品登録の窓口 {

    /** 商品を登録して、商品コードを返す。読みは名称と同じにする。規則に合わなければ、理由つきで断る。 */
    商品コード 登録する(String 名称, 取扱の指定 取扱, 課税の指定 課税, 値付け 値付け);
}
