package com.example.productionmanagement.material.application;

import com.example.productionmanagement.material.domain.在庫一覧;
import com.example.productionmanagement.material.domain.資材の数え直し;
import com.example.productionmanagement.material.domain.資材在庫リポジトリ;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 資材の在庫を調べ、実在庫に合わせる（US-45）。 */
@Service
public class 資材の棚卸 {

    private final 資材在庫リポジトリ 保管庫;
    private final 資材の照会 資材の照会;
    private final Clock clock;

    public 資材の棚卸(資材在庫リポジトリ 保管庫, 資材の照会 資材の照会, Clock clock) {
        this.資材の照会 = 資材の照会;
        this.保管庫 = 保管庫;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public 在庫一覧 在庫() {
        return 保管庫.在庫();
    }

    /** 画面に出した後で在庫が動いていれば、数え直してもらう。差がなければ、何も記録しない。 */
    @Transactional
    public boolean 確定する(資材の数え直し 数え直し, 確定要求ID 要求) {
        資材の照会.すべての資材().選ぶ(数え直し.資材());
        BigDecimal いま = 保管庫.押さえて数える(数え直し.資材());
        if (いま.compareTo(数え直し.帳簿数()) != 0) {
            throw new 登録済み("数えている間に在庫が動きました。もう一度数えて入力してください");
        }
        if (!数え直し.差がある()) {
            return false;
        }
        保管庫.調整する(数え直し, LocalDateTime.now(clock), 要求);
        return true;
    }
}
