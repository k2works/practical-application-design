package com.example.accounting.statement.presentation;

import com.example.accounting.ledger.domain.試算表の行;
import com.example.accounting.shared.CSV文書;
import com.example.accounting.shared.CSV欄;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import com.example.accounting.statement.application.科目別の残高;
import com.example.accounting.statement.domain.損益計算書;
import com.example.accounting.statement.domain.財務諸表の行;
import com.example.accounting.statement.domain.貸借対照表;
import com.example.accounting.statement.domain.貸借対照表の部;
import java.time.LocalDate;
import java.util.stream.Stream;

/** 財務諸表と科目別の残高を CSV の文書にする。金額は、区切りのない符号付きの数にする。 */
final class 財務諸表のCSV {

    private 財務諸表のCSV() {
    }

    static CSV文書 科目別の残高(科目別の残高 内容) {
        String 決算期 = String.valueOf(内容.期間().年度().値());
        String 開始日 = 内容.期間().開始日().toString();
        String 終了日 = 内容.期間().終了日().toString();
        return 見出し("決算期", "開始日", "終了日", "勘定科目コード", "勘定科目名", "借方合計", "貸方合計", "残高")
                .続けて(内容.試算表().行().stream().map(行 -> 残高の欄(new CSV欄[] {
                    CSV欄.文字(決算期), CSV欄.文字(開始日), CSV欄.文字(終了日)}, 行)));
    }

    private static CSV欄[] 残高の欄(CSV欄[] 期間, 試算表の行 行) {
        return Stream.concat(Stream.of(期間), Stream.of(CSV欄.文字(行.コード().値()), CSV欄.文字(行.名称().値()),
                CSV欄.金額(行.期間中().借方()), CSV欄.金額(行.期間中().貸方()), CSV欄.金額(行.終了残高())))
                .toArray(CSV欄[]::new);
    }

    static CSV文書 貸借対照表(貸借対照表 表, LocalDate 終了日) {
        Stream<財務諸表の行> 行 = Stream.of(
                        部の行("資産", 表.資産の部()), 部の行("負債", 表.負債の部()), 部の行("純資産", 表.純資産の部()),
                        Stream.of(合計("負債・純資産の合計", 表.負債と純資産の合計())))
                .flatMap(一つ -> 一つ);
        return 帳票("貸借対照表", 終了日, 行);
    }

    static CSV文書 損益計算書(損益計算書 表, LocalDate 終了日) {
        return 帳票("損益計算書", 終了日, 表.行().stream());
    }

    private static Stream<財務諸表の行> 部の行(String 名称, 貸借対照表の部 部) {
        return Stream.concat(部.行().stream(), Stream.of(合計(名称 + "の合計", 部.合計())));
    }

    private static 財務諸表の行 合計(String 名称, 金額 値) {
        return new 財務諸表の行(名称, 値, false, java.util.Optional.empty());
    }

    private static CSV文書 帳票(String 名称, LocalDate 終了日, Stream<財務諸表の行> 行) {
        return 見出し("帳票", "終了日", "項目", "勘定科目コード", "金額")
                .続けて(行.map(一つ -> new CSV欄[] {CSV欄.文字(名称), CSV欄.文字(終了日.toString()), CSV欄.文字(一つ.名称()),
                    CSV欄.文字(一つ.科目().map(勘定科目コード::値).orElse("")), CSV欄.金額(一つ.金額())}));
    }

    private static CSV文書 見出し(String... 名前) {
        return CSV文書.始め().行(Stream.of(名前).map(CSV欄::文字).toArray(CSV欄[]::new));
    }
}
