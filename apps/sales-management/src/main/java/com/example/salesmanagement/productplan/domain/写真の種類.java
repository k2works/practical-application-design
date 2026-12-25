package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 試作の写真の種類。中身の先頭の数バイトで判定する（名前や、送られた種類は信じない）。
 */
@ValueObject
public enum 写真の種類 {
    JPEG("image/jpeg"),
    PNG("image/png");

    private static final byte[] JPEGの先頭 = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNGの先頭 = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    private final String mediaType;

    写真の種類(String mediaType) {
        this.mediaType = mediaType;
    }

    /** 応答に付ける、内容の種類。 */
    public String 内容の種類() {
        return mediaType;
    }

    static 写真の種類 判定する(byte[] 内容) {
        if (始まる(内容, JPEGの先頭)) {
            return JPEG;
        }
        if (始まる(内容, PNGの先頭)) {
            return PNG;
        }
        throw new 業務ルール違反("写真は、JPEG か PNG にしてください");
    }

    private static boolean 始まる(byte[] 内容, byte[] 先頭) {
        if (内容.length < 先頭.length) {
            return false;
        }
        for (int i = 0; i < 先頭.length; i++) {
            if (内容[i] != 先頭[i]) {
                return false;
            }
        }
        return true;
    }
}
