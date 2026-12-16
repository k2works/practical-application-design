package com.example.salesmanagement.retail.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.retail.domain.取消の対象;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.権限違反;
import com.example.salesmanagement.shared.前日以前の取消の権限;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** 取消の許可：見つからない・取消済み・前日以前の権限を、取り消す前に確かめる。 */
class 取消の許可Test {

    private static final ZoneId 東京 = ZoneId.of("Asia/Tokyo");
    private static final LocalDate 今日 = LocalDate.of(2027, 3, 16);
    private static final Clock 時計 = Clock.fixed(今日.atTime(10, 0).atZone(東京).toInstant(), 東京);

    private final 店頭販売リポジトリ 販売一覧 = mock(店頭販売リポジトリ.class);

    @Test
    void 当日の販売は権限がなくても許される() {
        when(販売一覧.取消の対象を探す("TS-1")).thenReturn(Optional.of(new 取消の対象(1, 今日, false)));

        assertThat(許可(false).確かめる("TS-1").販売ID()).isEqualTo(1);
    }

    @Test
    void 前日の販売は権限がなければ断られ_あれば許される() {
        when(販売一覧.取消の対象を探す("TS-1")).thenReturn(Optional.of(new 取消の対象(1, 今日.minusDays(1), false)));

        取消の許可 権限なし = 許可(false);

        assertThatThrownBy(() -> 権限なし.確かめる("TS-1")).isInstanceOf(権限違反.class);
        assertThat(許可(true).確かめる("TS-1").販売ID()).isEqualTo(1);
    }

    @Test
    void 取消済みと存在しない販売は断られる() {
        when(販売一覧.取消の対象を探す("TS-1")).thenReturn(Optional.of(new 取消の対象(1, 今日, true)));
        when(販売一覧.取消の対象を探す("TS-2")).thenReturn(Optional.empty());

        取消の許可 許可 = 許可(true);

        assertThatThrownBy(() -> 許可.確かめる("TS-1"))
                .isInstanceOf(業務ルール違反.class).hasMessage("この販売はすでに取り消されています");
        assertThatThrownBy(() -> 許可.確かめる("TS-2"))
                .isInstanceOf(業務ルール違反.class).hasMessage("販売が見つかりません");
    }

    private 取消の許可 許可(boolean 権限) {
        前日以前の取消の権限 持つ = () -> 権限;
        return new 取消の許可(販売一覧, 持つ, 時計);
    }
}
