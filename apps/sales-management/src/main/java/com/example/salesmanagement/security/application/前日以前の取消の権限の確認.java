package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.操作;
import com.example.salesmanagement.shared.前日以前の取消の権限;
import com.example.salesmanagement.shared.操作者の提供;
import org.springframework.stereotype.Service;

/** 前日以前の販売を取り消せるかは、役割と操作の対応の表（前日以前の販売の取消）で決める。そのつど読む。 */
@Service
public class 前日以前の取消の権限の確認 implements 前日以前の取消の権限 {

    private final 認可の照会 認可;
    private final 操作者の提供 操作者;

    public 前日以前の取消の権限の確認(認可の照会 認可, 操作者の提供 操作者) {
        this.認可 = 認可;
        this.操作者 = 操作者;
    }

    @Override
    public boolean 持つ() {
        return 認可.許すか(new ログインID(操作者.ログインID()), 操作.前日以前の販売の取消);
    }
}
