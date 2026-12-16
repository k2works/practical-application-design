package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.util.AntPathMatcher;

/**
 * 画面の権限の各行に、役割別の権限テスト（認可Test）の要求が 1 件以上あることを確かめる（T37）。
 * 新しい URL を足して、認可Test の一覧に足し忘れると、ここで落ちる。
 */
class 権限の網羅Test {

    private static final AntPathMatcher 照合 = new AntPathMatcher();

    @Test
    void 画面の権限のどの行にも_認可Test_の要求がある() {
        List<String> 足りない行 = 画面の権限.一覧.stream()
                .filter(行 -> 認可Test.すべての要求の一覧().stream().noneMatch(要求 -> 覆う(行, 要求)))
                .map(行 -> 行.方式() + " " + 行.パス())
                .toList();

        assertThat(足りない行).as("認可Test の一覧にない画面の権限の行").isEmpty();
    }

    private static boolean 覆う(画面の権限.要求の権限 行, 認可Test.要求 要求) {
        String パス = 要求.パス().split("\\?")[0];
        return 行.方式().name().equals(要求.方式())
                && 行.操作().name().equals(要求.操作())
                && 照合.match(行.パス(), パス);
    }
}
