package com.example.accounting.security.application;

import com.example.accounting.security.domain.パスワードの暗号化;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.利用者の一覧;
import com.example.accounting.security.domain.初期パスワード;
import com.example.accounting.security.domain.利用者の台帳;
import com.example.accounting.security.domain.利用者の情報;
import com.example.accounting.security.domain.利用の状態;
import com.example.accounting.security.domain.役割;
import com.example.accounting.security.domain.登録利用者;
import com.example.accounting.shared.変更の前後;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.更新の競合;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.security.SecureRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 利用者の管理（US-24）。
 */
@Service
public class 利用者の管理 {

    private final 利用者の台帳 台帳;
    private final パスワードの暗号化 暗号化;
    private final 監査ログ 監査;
    private final SecureRandom random = new SecureRandom();

    public 利用者の管理(利用者の台帳 台帳, パスワードの暗号化 暗号化, 監査ログ 監査) {
        this.台帳 = 台帳;
        this.暗号化 = 暗号化;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 利用者の一覧 一覧を見る() {
        return 台帳.すべての利用者();
    }

    /** 仮のパスワードは、ここで返す 1 回だけ読める。 */
    @Transactional
    public 初期パスワード 登録する(利用者の情報 情報, 操作者 操作者) {
        初期パスワード 仮 = 初期パスワード.仮に作る(情報.ログインID(), random);
        台帳.新しい利用者を残す(情報, 暗号化.暗号化する(仮), 操作者);
        登録利用者 登録した = new 登録利用者(情報, 利用の状態.仮の());
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.登録, 対象(情報.ログインID()),
                変更の前後.新しく作った(登録した.記録の内容())));
        return 仮;
    }

    @Transactional
    public 初期パスワード 仮のパスワードを作り直す(ログインID ログインID, 操作者 操作者) {
        // 自分の分を作り直すと、値を読む前にログインが切れて、締め出される。
        if (ログインID.値().equals(操作者.ログインID())) {
            throw new 業務ルール違反("自分の仮のパスワードは作り直せません。ほかの管理部門の責任者に頼んでください。");
        }
        台帳.有効な責任者を押さえる().外せることを確かめる(ログインID);
        有効な利用者を読む(ログインID);
        初期パスワード 仮 = 初期パスワード.仮に作る(ログインID, random);
        台帳.仮のパスワードに戻す(ログインID, 暗号化.暗号化する(仮), 操作者);
        監査.残す(監査の記録.操作だけ(操作者, 監査操作.変更, 対象(ログインID)));
        return 仮;
    }

    @Transactional
    public void 役割を変える(ログインID ログインID, 役割 新しい役割, 操作者 操作者) {
        if (新しい役割 != 役割.管理部門の責任者) {
            台帳.有効な責任者を押さえる().外せることを確かめる(ログインID);
        }
        登録利用者 前 = 有効な利用者を読む(ログインID);
        台帳.役割を残す(ログインID, 新しい役割, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.権限変更, 対象(ログインID),
                変更の前後.変えた(前.記録の内容(), 前.役割を変えた(新しい役割).記録の内容())));
    }

    @Transactional
    public void 無効にする(ログインID ログインID, 操作者 操作者) {
        台帳.有効な責任者を押さえる().外せることを確かめる(ログインID);
        登録利用者 前 = 有効な利用者を読む(ログインID);
        台帳.停止を残す(ログインID, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.無効化, 対象(ログインID),
                変更の前後.変えた(前.記録の内容(), 前.停止した().記録の内容())));
    }

    /** 以前のパスワードは使えないようにして戻す。仮のパスワードは、ここで返す 1 回だけ読める。 */
    @Transactional
    public 初期パスワード 有効に戻す(ログインID ログインID, 操作者 操作者) {
        登録利用者 前 = 台帳.変えるために読む(ログインID)
                .filter(利用者 -> !利用者.状態().有効である())
                .orElseThrow(() -> new 業務ルール違反("無効な利用者ではありません: " + ログインID.値()));
        初期パスワード 仮 = 初期パスワード.仮に作る(ログインID, random);
        台帳.利用の再開を残す(ログインID, 暗号化.暗号化する(仮), 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.変更, 対象(ログインID),
                変更の前後.変えた(前.記録の内容(), 前.再開した().記録の内容())));
        return 仮;
    }

    @Transactional(readOnly = true)
    public int 版を見る(ログインID ログインID) {
        return 台帳.版を読む(ログインID).orElse(0);
    }

    @Transactional
    public void 氏名と連絡先を変える(ログインID ログインID, 利用者の名乗り 名乗り, int 版, 操作者 操作者) {
        登録利用者 前 = 有効な利用者を読む(ログインID);
        if (台帳.版を読む(ログインID).orElse(0) != 版) {
            throw new 更新の競合();
        }
        利用者の情報 新しい = 利用者の情報.入力から(ログインID.値(), 名乗り.氏名(), 名乗り.連絡先(), 前.情報().役割());
        台帳.氏名と連絡先を残す(新しい, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.変更, 対象(ログインID),
                変更の前後.変えた(前.記録の内容(), 前.情報を変えた(新しい).記録の内容())));
    }

    private 登録利用者 有効な利用者を読む(ログインID ログインID) {
        return 台帳.変えるために読む(ログインID)
                .filter(利用者 -> 利用者.状態().有効である())
                .orElseThrow(() -> new 業務ルール違反("有効な利用者ではありません: " + ログインID.値()));
    }

    private static 監査の対象 対象(ログインID ログインID) {
        return new 監査の対象("利用者マスタ", ログインID.値());
    }
}
