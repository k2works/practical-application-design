package com.example.accounting.journal.presentation;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * 確認の明細。
 * まとめて確定の確認で、下書きの明細の 1 件を出す。
 */
public record 確認の明細(
        String side, String account, String amount, String tax, String partner, String product) {

    static 確認の明細 画面の明細から作る(画面の明細 明細, 確認の名称 名称) {
        return new 確認の明細(明細.side(), 名称.科目().apply(明細.accountCode()),
                NumberFormat.getIntegerInstance(Locale.JAPAN).format(new BigDecimal(明細.amount())),
                名称.税区分().apply(明細.taxCode()), 名称.取引先().apply(明細.partnerCode()),
                名称.製品().apply(明細.productCode()));
    }

    /** コードから画面の名称を引く。無効にしたものは名称がないので、コードのまま出す。 */
    record 確認の名称(UnaryOperator<String> 科目, UnaryOperator<String> 税区分,
            UnaryOperator<String> 取引先, UnaryOperator<String> 製品) {

        static UnaryOperator<String> 引く(Map<String, String> 名称) {
            return コード -> 名称.getOrDefault(コード, コード);
        }
    }
}
