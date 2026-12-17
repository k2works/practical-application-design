package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.最終購入日の範囲;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 最後に買ってからの期間。「N 日以内」か「N 日以上前」を選ぶ（IT10 Q27）。 */
@ValueObject
public record 最終購入からの期間(期間の向き 向き, int 日数) {

    /** 日数の上限（約 10 年）。 */
    public static final int 日数の上限 = 3650;

    /** 期間の向き。問わないときは、日数を見ない。 */
    public enum 期間の向き {
        問わない,
        以内,
        以上前
    }

    public 最終購入からの期間 {
        if (向き == null) {
            throw new 業務ルール違反("期間の向きを指定してください");
        }
        if (向き != 期間の向き.問わない && (日数 < 0 || 日数 > 日数の上限)) {
            throw new 業務ルール違反("日数は 0〜" + 日数の上限 + " の範囲にしてください");
        }
    }

    public static 最終購入からの期間 問わない() {
        return new 最終購入からの期間(期間の向き.問わない, 0);
    }

    public static 最終購入からの期間 以内(int 日数) {
        return new 最終購入からの期間(期間の向き.以内, 日数);
    }

    public static 最終購入からの期間 以上前(int 日数) {
        return new 最終購入からの期間(期間の向き.以上前, 日数);
    }

    /** 絞り込みになっているか。「0 日以上前」は、今日までの購買がすべて合うので、指定していないのと同じ。 */
    public boolean 指定あり() {
        return 向き == 期間の向き.以内 || 向き == 期間の向き.以上前 && 日数 > 0;
    }

    /** 基準日から数えた、最後に買った日の範囲。 */
    public 最終購入日の範囲 範囲(LocalDate 基準日) {
        LocalDate さかのぼった日 = 基準日.minusDays(日数);
        return switch (向き) {
            case 問わない -> 最終購入日の範囲.なし();
            case 以内 -> new 最終購入日の範囲(さかのぼった日, null);
            case 以上前 -> new 最終購入日の範囲(null, さかのぼった日);
        };
    }
}
