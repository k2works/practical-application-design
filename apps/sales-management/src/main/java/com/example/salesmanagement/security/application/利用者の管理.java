package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.パスワード;
import com.example.salesmanagement.security.domain.パスワードの暗号化;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者の一覧;
import com.example.salesmanagement.security.domain.利用者の内容;
import com.example.salesmanagement.security.domain.利用者の詳細;
import com.example.salesmanagement.security.domain.利用者管理リポジトリ;
import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.security.domain.管理者の条件;
import com.example.salesmanagement.security.domain.部門一覧;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 専務による利用者の登録、変更、停止を進行する（US-23）。
 */
@Service
public class 利用者の管理 {

    private final 利用者管理リポジトリ 利用者一覧;
    private final 社員の発番 発番;
    private final パスワードの暗号化 暗号化;
    private final 監査の記録 監査;

    public 利用者の管理(利用者管理リポジトリ 利用者一覧, 社員の発番 発番, パスワードの暗号化 暗号化, 監査の記録 監査) {
        this.利用者一覧 = 利用者一覧;
        this.発番 = 発番;
        this.暗号化 = 暗号化;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 利用者の一覧 一覧() {
        return 利用者一覧.一覧();
    }

    @Transactional(readOnly = true)
    public Optional<利用者の詳細> 利用者を見る(ログインID ログインID) {
        return 利用者一覧.探す(ログインID);
    }

    @Transactional(readOnly = true)
    public 部門一覧 部門一覧() {
        return 利用者一覧.部門一覧();
    }

    /**
     * 社員と利用者を作る。初期パスワードは保存せず、呼び出し元に 1 回だけ返す。
     */
    @Transactional
    public パスワード 登録する(利用者の内容 内容) {
        内容.登録できるか確かめる();
        所属を確かめる(内容);
        if (利用者一覧.探す(内容.ログインID()).isPresent()) {
            throw new 業務ルール違反("このログイン ID は使われています");
        }
        パスワード 初期パスワード = パスワード.推測されにくい値(内容.ログインID());
        利用者一覧.登録する(発番.次の社員コード(), 内容, 暗号化.暗号化する(初期パスワード));
        記録する(監査操作.登録, 内容.ログインID(), "役割: " + 内容.役割().表示());
        return 初期パスワード;
    }

    @Transactional
    public void 変更する(利用者の内容 内容) {
        内容.変更できるか確かめる();
        所属を確かめる(内容);
        利用者の内容 変更前 = 利用者一覧.探す(内容.ログインID()).orElseThrow().内容();
        if (変更前.役割().役割一覧().contains(役割.管理者) && !内容.役割().役割一覧().contains(役割.管理者)) {
            管理者を確かめる(内容.ログインID());
        }
        利用者一覧.変更する(内容);
        if (!変更前.役割().equals(内容.役割())) {
            記録する(監査操作.権限変更, 内容.ログインID(), "役割: " + 変更前.役割().表示() + " → " + 内容.役割().表示());
        }
        if (!Objects.equals(変更前.氏名(), 内容.氏名()) || !Objects.equals(変更前.部門コード(), 内容.部門コード())) {
            記録する(監査操作.更新, 内容.ログインID(), "氏名・所属の変更");
        }
    }

    @Transactional
    public void 停止する(ログインID ログインID) {
        管理者を確かめる(ログインID);
        利用者一覧.停止する(ログインID);
        記録する(監査操作.更新, ログインID, "停止");
    }

    private void 所属を確かめる(利用者の内容 内容) {
        if (!利用者一覧.部門一覧().含むか(内容.部門コード())) {
            throw new 業務ルール違反("所属を選んでください");
        }
    }

    private void 管理者を確かめる(ログインID ログインID) {
        new 管理者の条件(利用者一覧.有効な管理者を排他して読む()).外してよいか確かめる(ログインID);
    }

    private void 記録する(監査操作 操作, ログインID 対象, String 備考) {
        監査.記録する(操作, new 記録の対象("利用者マスタ", 対象.値()), 備考);
    }
}
