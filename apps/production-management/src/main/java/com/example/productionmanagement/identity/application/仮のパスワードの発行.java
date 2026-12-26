package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.パスワードの暗号化;
import java.security.SecureRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;

/** 人に渡すパスワードを作る。口頭や紙で伝えるので、見間違えやすい文字（i、l、o、0、1）を使わない。 */
@Component
class 仮のパスワードの発行 {

    private static final String 使う文字 = "abcdefghjkmnpqrstuvwxyz23456789";
    private static final int 組の数 = 3;
    private static final int 組の文字数 = 4;

    private final SecureRandom 乱数 = new SecureRandom();
    private final パスワードの暗号化 暗号化;

    仮のパスワードの発行(パスワードの暗号化 暗号化) {
        this.暗号化 = 暗号化;
    }

    渡すパスワード 発行する() {
        パスワード 値 = new パスワード(IntStream.range(0, 組の数).mapToObj(_ -> 一組()).collect(Collectors.joining("-")));
        return new 渡すパスワード(値, 暗号化.暗号化する(値));
    }

    private String 一組() {
        return 乱数.ints(組の文字数, 0, 使う文字.length())
                .mapToObj(位置 -> String.valueOf(使う文字.charAt(位置)))
                .collect(Collectors.joining());
    }
}
