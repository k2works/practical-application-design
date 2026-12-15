package com.example.salesmanagement.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** 商品は物理削除しない。終わりは販売終了日で表す（US-03）。入口がないことを、コードと SQL で確かめる。 */
class 物理削除しないTest {

    private static final Path 商品のSQL = Path.of("src/main/resources/com/example/salesmanagement/product");

    @Test
    void 商品のリポジトリに削除の操作がない() {
        assertThat(Arrays.stream(商品リポジトリ.class.getMethods()).map(Method::getName))
                .noneMatch(名前 -> 名前.contains("削除") || 名前.toLowerCase(Locale.ROOT).contains("delete"));
    }

    @Test
    void 商品のマッパーに削除の_SQL_がない() throws IOException {
        try (Stream<Path> files = Files.walk(商品のSQL)) {
            assertThat(files.filter(file -> file.toString().endsWith(".xml"))
                            .map(物理削除しないTest::読む)
                            .toList())
                    .noneMatch(sql -> sql.toUpperCase(Locale.ROOT).contains("DELETE FROM"));
        }
    }

    private static String 読む(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
