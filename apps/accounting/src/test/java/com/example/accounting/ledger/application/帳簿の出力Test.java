package com.example.accounting.ledger.application;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.period.domain.期間;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.決算期;
import com.example.accounting.shared.監査ログ;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class 帳簿の出力Test {

    /** 持ち出しの記録が残らないまま、帳簿を渡さない。 */
    @Test
    void 監査に残せなければ_出力しない() {
        監査ログ 監査 = mock(監査ログ.class);
        doThrow(new IllegalStateException("記録できない")).when(監査).残す(any());
        帳簿の出力 出力 = new 帳簿の出力(mock(試算表の照会.class), mock(総勘定元帳の照会.class), 監査);
        照会する期間 期間 = new 照会する期間(new 決算期(2027), new 月度(1), new 月度(1),
                new 期間(LocalDate.of(2027, 4, 1), LocalDate.of(2027, 4, 30)));
        操作者 経理 = new 操作者("keiri");

        assertThatThrownBy(() -> 出力.合計残高試算表(期間, 経理)).isInstanceOf(IllegalStateException.class);
    }
}
