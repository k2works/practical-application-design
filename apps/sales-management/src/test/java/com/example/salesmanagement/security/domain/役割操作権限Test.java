package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

/** 役割に許す操作は設定として変えられる。管理者は変えられない（US-24）。 */
class 役割操作権限Test {

    private static final 役割操作権限 権限 = new 役割操作権限(Map.of(役割.経理, Set.of(操作.売上の参照)));

    @Test
    void 役割に許す操作を置き換える() {
        役割操作権限 変更後 = 権限.置き換える(役割.経理, 操作の集まり.of(操作.顧客));

        assertThat(変更後.操作(役割.経理)).isEqualTo(操作の集まり.of(操作.顧客));
    }

    @Test
    void 管理者の操作は変えられない() {
        操作の集まり 何もなし = 操作の集まり.of();

        Supplier<役割操作権限> 変更 = () -> 権限.置き換える(役割.管理者, 何もなし);

        assertThatThrownBy(変更::get)
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("管理者");
    }
}
