package com.example.productionmanagement;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * コードのあるパッケージには、必ず package-info.java がある。
 * 新しいコンテキストを足したとき、直下や層の package-info を忘れないための検査。
 */
class パッケージの説明Test {

    private static final Path ソース = Path.of("src/main/java");

    @Test
    void コードのあるパッケージはすべてpackage_infoを持つ() throws IOException {
        List<Path> 足りないパッケージ;
        try (Stream<Path> 全体 = Files.walk(ソース)) {
            足りないパッケージ = 全体
                    .filter(Files::isDirectory)
                    .filter(パッケージの説明Test::コードがある)
                    .filter(パッケージ -> !Files.exists(パッケージ.resolve("package-info.java")))
                    .toList();
        }

        assertThat(足りないパッケージ).as("package-info.java が無いパッケージ").isEmpty();
    }

    @Test
    void コンテキストの直下にもpackage_infoがある() throws IOException {
        Path ルート = ソース.resolve("com/example/productionmanagement");
        List<Path> 足りないコンテキスト;
        try (Stream<Path> 直下 = Files.list(ルート)) {
            足りないコンテキスト = 直下
                    .filter(Files::isDirectory)
                    .filter(コンテキスト -> !Files.exists(コンテキスト.resolve("package-info.java")))
                    .toList();
        }

        assertThat(足りないコンテキスト).as("直下に package-info.java が無いコンテキスト").isEmpty();
    }

    private static boolean コードがある(Path パッケージ) {
        try (Stream<Path> 中身 = Files.list(パッケージ)) {
            return 中身.anyMatch(ファイル -> ファイル.toString().endsWith(".java"));
        } catch (IOException 例外) {
            throw new IllegalStateException(例外);
        }
    }
}
