package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.仕訳の分類;
import com.example.accounting.journal.domain.仕訳区分;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.決算期;
import java.time.LocalDate;

/**
 * 仕訳の行。
 */
public record 仕訳の行(
        int id, LocalDate entryDate, int year, int month, String description, String inputBy, String category,
        int closing, int reversal) {

    会計期間ID 期間() {
        return new 会計期間ID(new 決算期(year), new 月度(month));
    }

    仕訳の分類 分類() {
        return new 仕訳の分類(仕訳区分.valueOf(category), closing != 0, reversal != 0);
    }
}
