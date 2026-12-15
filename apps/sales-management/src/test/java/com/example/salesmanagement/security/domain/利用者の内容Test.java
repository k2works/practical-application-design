package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 利用者の登録と変更で入力する内容の規則（US-23）。 */
class 利用者の内容Test {

    @Test
    void 氏名と所属と1つ以上の役割がそろえば作れる() {
        assertThatCode(内容("taro.y_1-a", "山田 太郎", 役割の集まり.of(役割.店舗スタッフ, 役割.経理))::登録できるか確かめる)
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "ab|山田|ログイン ID",
        "山田|山田|ログイン ID",
        "new|山田|ログイン ID",
        "yamada|' '|氏名"
    })
    void 規則に合わない入力は理由を示して拒否する(String ログインID, String 氏名, String 理由) {
        assertThatThrownBy(内容(ログインID, 氏名, 役割の集まり.of(役割.経理))::登録できるか確かめる)
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining(理由);
    }

    @Test
    void 役割がなければ拒否する() {
        assertThatThrownBy(内容("yamada", "山田", 役割の集まり.of())::登録できるか確かめる)
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("役割");
    }

    private static 利用者の内容 内容(String ログインID, String 氏名, 役割の集まり 役割) {
        return new 利用者の内容(new ログインID(ログインID), 氏名, "121000", 役割);
    }
}
