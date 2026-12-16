package com.example.salesmanagement.retail.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.retail.domain.下書きの行;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.retail.domain.店頭販売番号;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.retail.domain.販売の金額;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.金額;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

/** 同じ要求が同時に届き、相手が先に記録した場合。実際の重なりは時機に左右されるため、代役で確かめる。 */
class 店頭販売の確定Test {

    private final 店頭販売リポジトリ 販売一覧 = mock(店頭販売リポジトリ.class);
    private final 店頭販売の記録係 記録係 = mock(店頭販売の記録係.class);

    @Test
    void 記録が重複したら相手の記録を返す() {
        UUID 確定要求ID = UUID.randomUUID();
        下書き 内容 = new 下書き(List.of(new 下書きの行(new 商品コード("PD000001"), 1)));
        記録した販売 相手の記録 = new 記録した販売(
                new 店頭販売番号("TS-20270209-0001"),
                内容,
                new 販売の金額(new 金額(100), new 金額(8), new 金額(108)));
        when(販売一覧.探す(確定要求ID)).thenReturn(Optional.empty()).thenReturn(Optional.of(相手の記録));
        when(記録係.記録する(確定要求ID, 内容, 会計の付帯.なし)).thenThrow(new DuplicateKeyException("確定要求ID"));

        記録した販売 応答 = new 店頭販売の確定(販売一覧, 記録係, 顧客 -> true).確定する(確定要求ID, 内容);

        assertThat(応答).isEqualTo(相手の記録);
    }
}
