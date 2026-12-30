package com.example.accounting.ledger.presentation;

import static com.example.accounting.ledger.presentation.試算表の行の表示.桁を区切る;

import com.example.accounting.ledger.domain.元帳の行;
import com.example.accounting.ledger.domain.総勘定元帳;
import com.example.accounting.shared.勘定科目コード;
import java.util.List;
import java.util.Map;

/**
 * 元帳の表示。
 */
public record 元帳の表示(
        String opening, List<元帳の行の表示> rows, String debitTotal, String creditTotal, String closing) {

    public 元帳の表示 {
        rows = List.copyOf(rows);
    }

    static 元帳の表示 元帳から作る(総勘定元帳 元帳, Map<String, String> 科目の名称) {
        return new 元帳の表示(桁を区切る(元帳.開始残高()),
                元帳.行().値().stream().map(行 -> 行を作る(行, 科目の名称)).toList(),
                桁を区切る(元帳.行().借方の合計()), 桁を区切る(元帳.行().貸方の合計()), 桁を区切る(元帳.終了残高()));
    }

    private static 元帳の行の表示 行を作る(元帳の行 行, Map<String, String> 科目の名称) {
        String 相手 = 行.動き().相手科目().map(勘定科目コード::値).map(科目の名称::get).orElse("諸口");
        return new 元帳の行の表示(行.動き().仕訳().値(), 行.動き().起票日().toString(), 行.動き().通し番号().値(),
                行.動き().摘要(), 行.動き().印().文(), 相手, 桁を区切る(行.動き().借方()), 桁を区切る(行.動き().貸方()), 桁を区切る(行.残高()));
    }
}
