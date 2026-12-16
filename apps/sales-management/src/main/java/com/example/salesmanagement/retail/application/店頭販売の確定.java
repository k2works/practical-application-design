package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.shared.annotation.livingdocument.GuidedTour;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客の存在の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * 店頭販売を確定する。同じ確定要求 ID の再送は、記録済みの販売を返し、二重に記録しない。
 */
@GuidedTour(rank = 30,
        description = "二重記録を防ぐ場所。同じ確定要求 ID が記録済みなら、その結果を返す。初めてなら記録係に任せる。")
@Service
public class 店頭販売の確定 {

    private final 店頭販売リポジトリ 販売一覧;
    private final 店頭販売の記録係 記録係;
    private final 顧客の存在の照会 顧客の存在;

    public 店頭販売の確定(店頭販売リポジトリ 販売一覧, 店頭販売の記録係 記録係, 顧客の存在の照会 顧客の存在) {
        this.販売一覧 = 販売一覧;
        this.記録係 = 記録係;
        this.顧客の存在 = 顧客の存在;
    }

    /** 匿名で、支払手段も選ばない確定。 */
    public 記録した販売 確定する(UUID 確定要求ID, 下書き 下書き) {
        return 確定する(確定要求ID, 下書き, 会計の付帯.なし);
    }

    public 記録した販売 確定する(UUID 確定要求ID, 下書き 下書き, 会計の付帯 付帯) {
        Optional<記録した販売> 記録済み = 販売一覧.探す(確定要求ID);
        if (記録済み.isPresent()) {
            return 記録済み.get().再送に応える(下書き, 付帯);
        }
        顧客を確かめる(付帯);
        try {
            return 記録係.記録する(確定要求ID, 下書き, 付帯);
        } catch (DuplicateKeyException 重複) {
            // 同じ要求が同時に届き、相手が先に記録した。こちらの記録は取り消されているので、相手の記録を返す。
            return 販売一覧.探す(確定要求ID)
                    .orElseThrow(() -> 重複)
                    .再送に応える(下書き, 付帯);
        }
    }

    private void 顧客を確かめる(会計の付帯 付帯) {
        Optional<顧客番号> 顧客 = 付帯.顧客();
        if (顧客.isPresent() && !顧客の存在.存在する(顧客.get())) {
            throw new 業務ルール違反("顧客が見つかりません");
        }
    }
}
