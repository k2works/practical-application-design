package com.example.accounting.ledger.presentation;

import com.example.accounting.ledger.application.試算表の照会結果;
import com.example.accounting.ledger.domain.合計残高試算表;
import java.util.List;

/**
 * 試算表の表示。
 */
public record 試算表の表示(
        List<試算表の行の表示> rows, String debitTotal, String creditTotal, boolean balanced, int draftCount) {

    public 試算表の表示 {
        rows = List.copyOf(rows);
    }

    static 試算表の表示 結果から作る(試算表の照会結果 結果) {
        合計残高試算表 試算表 = 結果.試算表();
        return new 試算表の表示(試算表.行().stream().map(試算表の行の表示::行から作る).toList(),
                試算表の行の表示.桁を区切る(試算表.借方の合計()), 試算表の行の表示.桁を区切る(試算表.貸方の合計()),
                試算表.貸借が一致する(), 結果.下書きの件数());
    }
}
