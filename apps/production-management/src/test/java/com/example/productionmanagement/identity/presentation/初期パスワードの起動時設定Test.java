package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.productionmanagement.identity.application.初期パスワードの設定;
import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@ExtendWith(OutputCaptureExtension.class)
class 初期パスワードの起動時設定Test {

    private static final ログインID 管理者 = new ログインID("admin");

    private final 初期パスワードの設定 設定 = mock(初期パスワードの設定.class);

    @Test
    void 未設定なら渡された値を設定する(CapturedOutput 出力) {
        when(設定.未設定である(管理者)).thenReturn(true);

        起動する("correct-horse");

        verify(設定).設定する(管理者, new パスワード(管理者, "correct-horse"), true);
        assertThat(出力).doesNotContain("correct-horse");
    }

    @Test
    void デモの利用者にも_未設定なら同じ値を設定する() {
        ログインID 計画担当 = new ログインID("planner");
        when(設定.未設定である(計画担当)).thenReturn(true);

        起動する("correct-horse");

        verify(設定).設定する(計画担当, new パスワード(計画担当, "correct-horse"), true);
        verify(設定, never()).設定する(eq(管理者), any(), anyBoolean());
    }

    @Test
    void 設定済みなら渡された値を使わない() {
        起動する("short");

        verify(設定, never()).設定する(any(), any(), anyBoolean());
    }

    @Test
    void 値がなければ警告を出して_未設定のまま起動する(CapturedOutput 出力) {
        when(設定.未設定である(管理者)).thenReturn(true);

        起動する("");

        verify(設定, never()).設定する(any(), any(), anyBoolean());
        assertThat(出力).contains("WARN", "PRODMGMT_INITIAL_PASSWORD_ADMIN");
    }

    @Test
    void 短い値なら起動を止め_値は出さない() {
        when(設定.未設定である(管理者)).thenReturn(true);

        assertThatThrownBy(() -> 起動する("short"))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageNotContaining("short");
    }

    private void 起動する(String 値) {
        new 初期パスワードの起動時設定(設定, 値, true, new デモの利用者(Map.of("planner", "生産管理課")))
                .run(new DefaultApplicationArguments());
    }
}
