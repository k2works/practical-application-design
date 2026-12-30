package com.example.accounting.closing.presentation;

import com.example.accounting.closing.application.締めの通知;
import com.example.accounting.period.domain.差し戻しの理由;

/** ヘッダーの通知の 1 行。押すと、該当の月次締めを開く。 */
public record 通知の欄(int 決算期, int 月度, String 文) {

    static 通知の欄 通知から作る(締めの通知 通知) {
        var 開始日 = 通知.期間().範囲().開始日();
        String 月 = "%d年%d月".formatted(開始日.getYear(), 開始日.getMonthValue());
        String 文 = 通知.操作().理由().map(差し戻しの理由::値)
                .map(理由 -> "%sの締めが差し戻されました：%s".formatted(月, 理由))
                .orElseGet(() -> "%sの締めの申請が届いています".formatted(月));
        return new 通知の欄(通知.期間().番号().決算期().値(), 通知.期間().番号().月度().値(), 文);
    }
}
