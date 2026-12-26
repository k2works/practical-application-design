package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者の内容;
import com.example.productionmanagement.identity.domain.利用者台帳;
import com.example.productionmanagement.identity.domain.利用者状態;
import com.example.productionmanagement.identity.domain.監査操作;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 管理者が利用者の内容を変え、止め、再開する（US-37）。変更は 1 つずつ行い、管理者を必ず残す。 */
@Service
public class 利用者の変更 {

    private final 変更の始まり 始まり;
    private final 利用者台帳 台帳;
    private final 業務の監査 監査;

    public 利用者の変更(変更の始まり 始まり, 利用者台帳 台帳, 業務の監査 監査) {
        this.始まり = 始まり;
        this.台帳 = 台帳;
        this.監査 = 監査;
    }

    /** 画面を開いたときの版と違えば、ほかの人が先に変えている。 */
    @Transactional
    public void 変更する(ログインID ログインID, 利用者の内容 内容, int 開いたときの版) {
        利用者 前 = 始まり.読む(ログインID);
        if (前.版().内容() != 開いたときの版) {
            throw new 登録済み("ほかの人が先に変えました。いまの内容を確かめて、もう一度入力してください");
        }
        内容.確かめる();
        台帳.すべての部門().選ぶ(内容.部門());
        台帳.内容を残す(ログインID, 内容);
        if (!前.内容().役割().equals(内容.役割())) {
            台帳.ログインを切る(ログインID);
            監査.利用者を操作した(ログインID, 監査操作.権限変更,
                    "役割：%s から %s へ".formatted(前.内容().役割().表示(), 内容.役割().表示()));
        }
        管理者が残るか確かめる();
    }

    @Transactional
    public void 停止する(ログインID ログインID) {
        始まり.読む(ログインID);
        台帳.状態を残す(ログインID, 利用者状態.停止);
        台帳.ログインを切る(ログインID);
        監査.利用者を操作した(ログインID, 監査操作.更新, "停止");
        管理者が残るか確かめる();
    }

    @Transactional
    public void 再開する(ログインID ログインID) {
        始まり.読む(ログインID);
        台帳.状態を残す(ログインID, 利用者状態.有効);
        監査.利用者を操作した(ログインID, 監査操作.更新, "再開");
    }

    private void 管理者が残るか確かめる() {
        if (台帳.有効な管理者の数() == 0) {
            throw new 業務ルール違反("管理者がいなくなるので、この変更はできません。先に、ほかの管理者を登録してください");
        }
    }
}
