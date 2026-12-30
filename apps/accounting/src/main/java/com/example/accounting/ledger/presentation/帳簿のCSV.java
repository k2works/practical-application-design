package com.example.accounting.ledger.presentation;

import com.example.accounting.ledger.application.試算表の照会結果;
import com.example.accounting.ledger.domain.元帳の行;
import com.example.accounting.ledger.domain.総勘定元帳;
import com.example.accounting.ledger.domain.試算表の行;
import com.example.accounting.shared.CSV文書;
import com.example.accounting.shared.CSV欄;
import com.example.accounting.shared.勘定科目コード;
import java.util.Map;
import java.util.stream.Stream;

/** 帳簿を CSV の文書にする。列は画面と同じ並びにする。 */
final class 帳簿のCSV {

    private 帳簿のCSV() {
    }

    static CSV文書 合計残高試算表(試算表の照会結果 結果) {
        return 見出し("科目コード", "勘定科目", "残高の側", "開始残高", "借方合計", "貸方合計", "終了残高")
                .続けて(結果.試算表().行().stream().map(帳簿のCSV::試算表の欄))
                .行(CSV欄.文字("合計"), CSV欄.空(), CSV欄.空(), CSV欄.空(),
                        CSV欄.金額(結果.試算表().借方の合計()), CSV欄.金額(結果.試算表().貸方の合計()), CSV欄.空());
    }

    static CSV文書 総勘定元帳(総勘定元帳 元帳, Map<String, String> 科目の名称) {
        return 見出し("日付", "仕訳番号", "摘要", "訂正", "相手科目", "借方", "貸方", "残高")
                .行(CSV欄.空(), CSV欄.空(), CSV欄.文字("開始残高"), CSV欄.空(), CSV欄.空(), CSV欄.空(), CSV欄.空(),
                        CSV欄.金額(元帳.開始残高()))
                .続けて(元帳.行().値().stream().map(行 -> 元帳の欄(行, 科目の名称)))
                .行(CSV欄.空(), CSV欄.空(), CSV欄.文字("合計"), CSV欄.空(), CSV欄.空(),
                        CSV欄.金額(元帳.行().借方の合計()), CSV欄.金額(元帳.行().貸方の合計()), CSV欄.金額(元帳.終了残高()));
    }

    private static CSV文書 見出し(String... 名前) {
        return CSV文書.始め().行(Stream.of(名前).map(CSV欄::文字).toArray(CSV欄[]::new));
    }

    private static CSV欄[] 試算表の欄(試算表の行 行) {
        return new CSV欄[] {CSV欄.文字(行.コード().値()), CSV欄.文字(行.名称().値()), CSV欄.文字(行.残高の側().name()),
            CSV欄.金額(行.開始残高()), CSV欄.金額(行.期間中().借方()), CSV欄.金額(行.期間中().貸方()),
            CSV欄.金額(行.終了残高())};
    }

    private static CSV欄[] 元帳の欄(元帳の行 行, Map<String, String> 科目の名称) {
        String 相手 = 行.動き().相手科目().map(勘定科目コード::値).map(科目の名称::get).orElse("諸口");
        return new CSV欄[] {CSV欄.文字(行.動き().起票日().toString()), CSV欄.文字(行.動き().通し番号().値()),
            CSV欄.文字(行.動き().摘要()), CSV欄.文字(行.動き().印().文()), CSV欄.文字(相手), CSV欄.金額(行.動き().借方()), CSV欄.金額(行.動き().貸方()),
            CSV欄.金額(行.残高())};
    }
}
