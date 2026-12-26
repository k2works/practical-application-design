package com.example.accounting.period.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.shared.操作者;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** 期間を残せなければ、年度も残さない。 */
@SpringBootTest
@ActiveProfiles("dev")
class 会計年度の作成の取り消しTest {

    @Autowired
    private 会計年度の作成 作成;

    @MockitoBean
    private 会計期間リポジトリ 期間の記録;

    @Test
    void 途中で失敗すると年度も残らない() {
        doThrow(new IllegalStateException("途中の失敗")).when(期間の記録).新しい期間を残す(any(), any());

        var 開始日 = LocalDate.of(2027, 4, 1);
        var 作成者 = new 操作者("keiri");
        assertThatThrownBy(() -> 作成.作る(開始日, 作成者))
                .isInstanceOf(IllegalStateException.class);

        assertThat(作成.年度の一覧を見る().値()).isEmpty();
    }
}
