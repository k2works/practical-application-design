package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 試作の写真。JPEG か PNG で、1 MB まで（E3）。中身は不変で、外から書き換えられない。
 */
@ValueObject
public final class 試作の写真 {

    /** 1 MB。 */
    public static final int 上限 = 1_048_576;

    private final 写真の種類 判定した種類;
    private final byte[] 中身;

    private 試作の写真(写真の種類 種類, byte[] 内容) {
        this.判定した種類 = 種類;
        this.中身 = 内容.clone();
    }

    /** 画面から受けた中身を検査して、写真にする。 */
    public static 試作の写真 作る(byte[] 受けた中身) {
        if (受けた中身 == null || 受けた中身.length == 0) {
            throw new 業務ルール違反("写真がありません");
        }
        if (受けた中身.length > 上限) {
            throw new 業務ルール違反("写真は、1 MB までにしてください");
        }
        return new 試作の写真(写真の種類.判定する(受けた中身), 受けた中身);
    }

    /** 保管したものを、写真に戻す（検査済みの中身）。 */
    public static 試作の写真 復元する(写真の種類 種類, byte[] 保管した中身) {
        return new 試作の写真(種類, 保管した中身);
    }

    public 写真の種類 種類() {
        return 判定した種類;
    }

    public byte[] 内容() {
        return 中身.clone();
    }

    public int 大きさ() {
        return 中身.length;
    }
}
