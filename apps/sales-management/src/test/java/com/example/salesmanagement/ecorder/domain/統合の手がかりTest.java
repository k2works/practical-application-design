package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class 統合の手がかりTest {

    @Test
    void 電話はハイフンを取り除いた値で_メールは空白と大小を揃える() {
        統合の手がかり 手がかり = 統合の手がかり.から(EC顧客.作る("見本 花子", " Hanako@Example.COM ", "090-0000-0001", true));

        assertThat(手がかり.電話().orElseThrow().値()).isEqualTo("09000000001");
        assertThat(手がかり.メール()).isEqualTo("hanako@example.com");
    }

    @Test
    void 電話が無ければ_電話の手がかりは無い() {
        統合の手がかり 手がかり = 統合の手がかり.から(EC顧客.作る("見本 花子", "hanako@example.com", null, false));

        assertThat(手がかり.電話()).isEmpty();
    }

    @Test
    void 氏名は手がかりに含めない() {
        assertThat(Arrays.stream(統合の手がかり.class.getRecordComponents()).map(RecordComponent::getName))
                .containsExactlyInAnyOrder("電話の値", "メール");
    }
}
