package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.操作;
import com.example.salesmanagement.shared.七日より前の後入力の権限;
import com.example.salesmanagement.shared.操作者の提供;
import org.springframework.stereotype.Service;

/** 7 日より前の後入力は、役割と操作の対応の表（7 日より前の後入力）で決める。そのつど読む。 */
@Service
public class 七日より前の後入力の権限の確認 implements 七日より前の後入力の権限 {

    private final 認可の照会 認可;
    private final 操作者の提供 操作者;

    public 七日より前の後入力の権限の確認(認可の照会 認可, 操作者の提供 操作者) {
        this.認可 = 認可;
        this.操作者 = 操作者;
    }

    @Override
    public boolean 持つ() {
        return 認可.許すか(new ログインID(操作者.ログインID()), 操作.七日より前の後入力);
    }
}
