package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.domain.操作;
import com.example.salesmanagement.security.domain.操作の集まり;

/**
 * 役割と操作の対応の画面に並べる、役割 1 つ分。
 */
public record 役割の表示(String 名称, 操作の集まり 許す操作, boolean 変更できる) {

    public boolean 許すか(操作 操作) {
        return 許す操作.含むか(操作);
    }
}
