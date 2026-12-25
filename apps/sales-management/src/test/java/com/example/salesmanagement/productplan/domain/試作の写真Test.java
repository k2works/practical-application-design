package com.example.salesmanagement.productplan.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/** 試作の写真の検査。種類は中身の先頭で判定する（JPEG・PNG）。1 MB まで（E3）。 */
class 試作の写真Test {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 1, 2, 3};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 1};

    @Test
    void JPEG_と_PNG_は_中身から種類を判定して受ける() {
        assertThat(試作の写真.作る(JPEG).種類()).isEqualTo(写真の種類.JPEG);
        assertThat(試作の写真.作る(PNG).種類()).isEqualTo(写真の種類.PNG);
        assertThat(試作の写真.作る(JPEG).種類().内容の種類()).isEqualTo("image/jpeg");
    }

    @Test
    void 写真の中身は_外から書き換えられない() {
        byte[] 元 = JPEG.clone();
        試作の写真 写真 = 試作の写真.作る(元);

        元[0] = 0;
        写真.内容()[1] = 0;

        assertThat(写真.内容()).containsExactly(JPEG);
        assertThat(写真.大きさ()).isEqualTo(JPEG.length);
    }

    @Test
    void 画像でない中身は_拡張子や名前によらず断る() {
        byte[] 文字 = "GIF89a....".getBytes(java.nio.charset.StandardCharsets.UTF_8);

        assertThatThrownBy(() -> 試作の写真.作る(文字))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("JPEG か PNG");
    }

    @Test
    void 空の中身は断る() {
        assertThatThrownBy(() -> 試作の写真.作る(new byte[0]))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("写真がありません");
    }

    @Test
    void 写真は_1_MB_まで_超えたら断り_ちょうどは受ける() {
        byte[] 大きい = Arrays.copyOf(JPEG, 1_048_577);
        byte[] ちょうど = Arrays.copyOf(JPEG, 1_048_576);

        assertThatThrownBy(() -> 試作の写真.作る(大きい))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("1 MB");
        assertThat(試作の写真.作る(ちょうど).大きさ()).isEqualTo(1_048_576);
    }
}
