package com.example.accounting.security.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.master.application.勘定科目の登録;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.period.application.会計年度の作成;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.記録の初期化;
import java.time.LocalDate;
import java.util.Optional;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** 監査に残せなければ、業務の操作も成立しない（US-26）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 監査の失敗の取り消しTest {

    private static final 操作者 経理 = new 操作者("keiri");

    @Autowired
    private 勘定科目の登録 科目の登録;

    @Autowired
    private 会計年度の作成 年度の作成;

    @Autowired
    private 下書きの保存 保存;

    @Autowired
    private 仕訳の確定 確定;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    @MockitoBean
    private 監査ログ 監査;

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 科目は登録されない() {
        var コード = new 勘定科目コード("11410");
        var 科目 = 勘定科目.新しく作る(コード, new 勘定科目名("売掛金"),
                new 科目の分類(取引要素区分.資産, Optional.empty()), 表示順.コードと同じ(コード));

        監査に失敗する(() -> 科目の登録.登録する(科目, 経理));

        assertThat(科目の登録.一覧を見る().値()).doesNotContain(科目);
    }

    @Test
    void 会計年度は作られない() {
        監査に失敗する(() -> 年度の作成.作る(LocalDate.of(2027, 4, 1), 経理));

        assertThat(年度の作成.年度の一覧を見る().値()).isEmpty();
        assertThat(年度の作成.期間の一覧を見る().値()).isEmpty();
    }

    @Test
    void 仕訳は確定しない() {
        doNothing().when(監査).残す(any());
        準備.用意する();
        仕訳ID 番号 = 保存.保存する(new 保存要求ID("save-1"), 仕訳の例.税込の売上("2027-04-10", 1_000), 経理)
                .下書き().番号();

        監査に失敗する(() -> 確定.確定する(番号, new 確定要求ID("confirm-1"), 経理));

        assertThat(確定.確定した仕訳(番号)).isEmpty();
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"月次勘定科目残高\"", Integer.class)).isZero();
    }

    private void 監査に失敗する(ThrowingCallable 操作) {
        doThrow(new IllegalStateException("監査に残せない")).when(監査).残す(any());

        assertThatThrownBy(操作).hasMessage("監査に残せない");
    }
}
