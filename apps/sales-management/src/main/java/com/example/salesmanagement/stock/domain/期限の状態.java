package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期限の状態。残日数と、温度帯の閾値から導く（列には持たない）。残日数が負なら期限切れ、閾値以下なら期限間近。
 */
@ValueObject
public enum 期限の状態 {
    期限内, 期限間近, 期限切れ;

    /** 残日数（期限の日までの日数。当日は 0、切れていれば負）と、期限間近とする閾値の日数から、状態を決める。 */
    public static 期限の状態 判定する(long 残日数, int 閾値日数) {
        if (残日数 < 0) {
            return 期限切れ;
        }
        return 残日数 <= 閾値日数 ? 期限間近 : 期限内;
    }

    /** 利用者に知らせる状態か（期限内は知らせない）。 */
    public boolean 通知の対象() {
        return this != 期限内;
    }
}
