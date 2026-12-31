package com.example.accounting.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 操作。
 * 役割によって使えるかどうかが決まる操作（US-25）。どの役割が使えるかは、利用者を持つ側が決める。
 */
@ValueObject
public enum 操作 {
    仕訳の記帳,
    仕訳の照会,
    試算表の照会,
    勘定科目の照会,
    勘定科目の保守,
    製品と取引先の照会,
    製品と取引先の保守,
    会計期間の照会,
    会計年度の作成,
    締めの照会,
    締めの申請,
    締めの承認,
    利用者の管理,
    監査ログの照会,
    監査ログの出力
}
