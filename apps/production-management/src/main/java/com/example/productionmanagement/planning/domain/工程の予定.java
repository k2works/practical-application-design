package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程をいつ、どの設備で、何番目に行うか。決めていない項目は null。 */
@ValueObject
public record 工程の予定(LocalDate 予定日, 設備コード 設備, Integer 段取順) {

    public static final 工程の予定 未定 = new 工程の予定(null, null, null);

    private static final int 段取順の上限 = 999;

    public 工程の予定 {
        if (予定日 != null && !対象週.扱える(予定日)) {
            throw new 業務ルール違反("予定日は、2000 年から 2099 年までの日付にしてください");
        }
        if (段取順 != null && (予定日 == null || 設備 == null)) {
            throw new 業務ルール違反("段取順は、予定日と設備を決めてから入力してください");
        }
        if (段取順 != null && (段取順 < 1 || 段取順 > 段取順の上限)) {
            throw new 業務ルール違反("段取順は 1〜999 の整数で入力してください");
        }
    }

    /** 確定に必要な予定日と設備が決まっている。 */
    public boolean そろっている() {
        return 予定日 != null && 設備 != null;
    }

    /** 予定日と設備が決まり、段取順だけが空いている。 */
    public boolean 段取順を待つ() {
        return そろっている() && 段取順 == null;
    }

    public 工程の予定 段取順を付ける(int 順番) {
        return new 工程の予定(予定日, 設備, 順番);
    }

    boolean 週に入る(対象週 週) {
        return 予定日 != null && 週.含む(予定日);
    }
}
