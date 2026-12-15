package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.変更履歴;
import com.example.salesmanagement.security.domain.変更履歴リポジトリ;
import com.example.salesmanagement.shared.変更の種類;
import com.example.salesmanagement.shared.変更履歴の記録;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.記録の対象;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

/**
 * 変更履歴を、呼び出した業務と同じトランザクションで追記する。誰が・いつ変えたかは、ここで付ける。
 */
@Service
public class 変更履歴の記録係 implements 変更履歴の記録 {

    private final 変更履歴リポジトリ 保管庫;
    private final 操作者の提供 操作者;
    private final Clock 時計;

    public 変更履歴の記録係(変更履歴リポジトリ 保管庫, 操作者の提供 操作者, Clock 時計) {
        this.保管庫 = 保管庫;
        this.操作者 = 操作者;
        this.時計 = 時計;
    }

    @Override
    public void 記録する(記録の対象 対象, 変更の種類 種類, String 変更前, String 変更後) {
        保管庫.記録する(new 変更履歴(対象, 種類, LocalDateTime.now(時計), 操作者.ログインID(), 変更前, 変更後));
    }
}
