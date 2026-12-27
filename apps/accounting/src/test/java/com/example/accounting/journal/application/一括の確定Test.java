package com.example.accounting.journal.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.操作者;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.dao.CannotAcquireLockException;

class 一括の確定Test {

    private final 仕訳の確定 確定 = mock(仕訳の確定.class);

    /** 途中で止めると、先に確定した分が利用者に伝わらない。 */
    @Test
    void データベースの失敗が途中で起きても_残りを続けて結果を返す() {
        when(確定.確定する(eq(new 仕訳ID(1)), anyInt(), any(), any())).thenThrow(new CannotAcquireLockException("lock"));
        操作者 経理 = new 操作者("keiri");
        when(確定.確定する(eq(new 仕訳ID(2)), anyInt(), any(), any())).thenReturn(mock(確定仕訳.class));

        一括確定の結果 結果 = new 一括の確定(確定).まとめて確定する(
                List.of(指示(1), 指示(2)), 経理);

        assertThat(結果.できなかった()).extracting(一括確定の結果.失敗::理由)
                .containsExactly("確定できたか確認できません。一覧で状態を確かめてください。");
        verify(確定).確定する(new 仕訳ID(2), 1, new 確定要求ID("r-2"), 経理);
    }

    private static 確定の指示 指示(int 番号) {
        return new 確定の指示(new 仕訳ID(番号), 1, new 確定要求ID("r-" + 番号));
    }
}
