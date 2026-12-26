package com.example.productionmanagement.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** 利用者に割り当てられる役割の決まり（US-37、US-39）。 */
class 利用者の内容Test {

    private static final 部門コード 部門 = new 部門コード("200");

    @Test
    void 個人の利用者は_役割を兼ねられる() {
        assertThatCode(() -> 内容(false, 役割.営業, 役割.管理者).確かめる()).doesNotThrowAnyException();
    }

    @Test
    void 役割のない利用者は登録できない() {
        利用者の内容 内容 = 内容(false);

        assertThatThrownBy(内容::確かめる).isInstanceOf(業務ルール違反.class).hasMessage("役割を 1 つ以上選んでください");
    }

    @ParameterizedTest
    @EnumSource(value = 役割.class, names = {"製造課", "品質管理課"})
    void 共用端末の利用者は_現場の役割を_1_つ持つ(役割 現場) {
        assertThatCode(() -> 内容(true, 現場).確かめる()).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @EnumSource(value = 役割.class, mode = EnumSource.Mode.EXCLUDE, names = {"製造課", "品質管理課"})
    void 共用端末の利用者は_ほかの役割を持てない(役割 事務) {
        利用者の内容 内容 = 内容(true, 事務);

        assertThatThrownBy(内容::確かめる).isInstanceOf(業務ルール違反.class).hasMessageContaining("どちらか 1 つ");
    }

    @Test
    void 共用端末の利用者は_現場の役割も兼ねられない() {
        利用者の内容 内容 = 内容(true, 役割.製造課, 役割.品質管理課);

        assertThatThrownBy(内容::確かめる).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 役割は_画面に並べる順で示す() {
        assertThat(new 役割の集まり(Set.of(役割.管理者, 役割.営業)).表示()).isEqualTo("営業、管理者");
    }

    private static 利用者の内容 内容(boolean 共用端末, 役割... 役割) {
        return new 利用者の内容(new 利用者名("佐藤"), 部門, new 役割の集まり(Set.of(役割)), 共用端末);
    }
}
