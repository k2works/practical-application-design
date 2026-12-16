package com.example.salesmanagement.retail.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import org.junit.jupiter.api.Test;

/** 取消の理由は必須。その他は備考で補う。 */
class 販売の取消Test {

    @Test
    void 理由は必須() {
        assertThatThrownBy(() -> new 販売の取消(null, null))
                .isInstanceOf(業務ルール違反.class).hasMessage("取消の理由を選んでください");
    }

    @Test
    void その他は備考が必須() {
        assertThatThrownBy(() -> new 販売の取消(取消の理由.その他, " "))
                .isInstanceOf(業務ルール違反.class).hasMessage("理由がその他のときは、備考を入力してください");
    }

    @Test
    void その他以外は備考なしで取り消せる() {
        assertThat(new 販売の取消(取消の理由.入力の誤り, null).備考()).isEmpty();
    }

    @Test
    void 備考は200文字まで() {
        String 長い備考 = "あ".repeat(201);

        assertThatThrownBy(() -> new 販売の取消(取消の理由.その他, 長い備考))
                .isInstanceOf(業務ルール違反.class).hasMessage("備考は 200 文字までです");
    }

    @Test
    void 理由は名称から選べ_知らない名称は断る() {
        assertThat(取消の理由.名称から("客の都合")).isEqualTo(取消の理由.客の都合);
        assertThatThrownBy(() -> 取消の理由.名称から("気分"))
                .isInstanceOf(業務ルール違反.class).hasMessage("取消の理由を選んでください");
    }
}
