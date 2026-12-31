package com.example.accounting.closing.application;

import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.period.domain.締め操作;
import com.example.accounting.period.domain.締めの条件;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 締めの申請と取り下げ（UC-14、US-17）。
 * 会計期間の行をロックしてから条件を読むので、下書きの保存や確定と同時に進まない。
 */
@Service
@Transactional
public class 締めの申請 {

    private final 会計期間リポジトリ 期間の記録;
    private final 締めの条件の照会 条件の照会;
    private final 締めの記録 記録;

    public 締めの申請(会計期間リポジトリ 期間の記録, 締めの条件の照会 条件の照会, 締めの記録 記録) {
        this.期間の記録 = 期間の記録;
        this.条件の照会 = 条件の照会;
        this.記録 = 記録;
    }

    public void 申請する(会計期間ID 番号, boolean 期首残高がないことを承知した, 操作者 操作者) {
        会計期間 対象 = 記録.押さえる(番号);
        締めの条件 条件 = 条件の照会.条件(対象, 期間の記録.すべての期間());
        会計期間 申請中 = 対象.締めを申請する(条件);
        条件.承知を確かめる(期首残高がないことを承知した);
        記録.残す(申請中, 締め操作.申請, Optional.empty(), 操作者);
    }

    public void 取り下げる(会計期間ID 番号, 操作者 操作者) {
        記録.残す(記録.押さえる(番号).締めを取り下げる(), 締め操作.取り下げ, Optional.empty(), 操作者);
    }
}
