package com.example.salesmanagement.security.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.前日以前の取消の権限;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** 前日以前の取消は、役割と操作の対応の表で決まる。管理者（専務）だけが持つ。 */
@SpringBootTest
@ActiveProfiles("dev")
class 前日以前の取消の権限の確認Test {

    @Autowired
    private 前日以前の取消の権限 権限;

    @Test
    @WithMockUser("senmu")
    void 管理者は持つ() {
        assertThat(権限.持つ()).isTrue();
    }

    @Test
    @WithMockUser("staff")
    void 店舗スタッフは持たない() {
        assertThat(権限.持つ()).isFalse();
    }

    @Test
    @WithMockUser("nobody")
    void 利用者でなければ持たない() {
        assertThat(権限.持つ()).isFalse();
    }
}
