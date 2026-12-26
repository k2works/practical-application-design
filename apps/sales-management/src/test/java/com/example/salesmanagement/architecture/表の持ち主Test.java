package com.example.salesmanagement.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** コンテキストは、自分の表だけを SQL で読み書きする（アーキテクチャ 17、IT1 の指摘 H10）。 */
class 表の持ち主Test {

    private static final Path MAPPERS = Path.of("src/main/resources/com/example/salesmanagement");

    /** 表の名前の前半と、持ち主のコンテキスト。 */
    private static final Map<String, String> 持ち主 = Map.ofEntries(
            Map.entry("商品", "product"),
            Map.entry("販路別販売", "product"),
            Map.entry("ギフトセット", "product"),
            Map.entry("店頭販売", "retail"),
            Map.entry("提案", "proposal"),
            Map.entry("案内", "proposal"),
            Map.entry("消費税率", "retail"),
            Map.entry("売上", "sales"),
            Map.entry("採番", "sales"),
            Map.entry("利用者", "security"),
            Map.entry("役割", "security"),
            Map.entry("権限", "security"),
            Map.entry("監査", "security"),
            Map.entry("変更履歴", "security"),
            Map.entry("取引先", "customer"),
            Map.entry("顧客", "customer"),
            Map.entry("出荷先", "customer"),
            Map.entry("社員", "security"),
            Map.entry("部門", "security"),
            Map.entry("倉庫", "stock"),
            Map.entry("ロケーション", "stock"),
            Map.entry("入荷", "stock"),
            Map.entry("入出庫", "stock"),
            Map.entry("在庫", "stock"),
            Map.entry("引当", "stock"), Map.entry("完成入庫", "stock"), Map.entry("棚卸", "stock"),
            Map.entry("期限", "stock"),
            Map.entry("商品企画", "productplan"), Map.entry("企画", "productplan"),
            Map.entry("EC", "ecorder"));

    private static final Pattern 表 = Pattern.compile("(?:FROM|JOIN|INTO|UPDATE)\\s+\"([^\"]+)\"");

    @Test
    void どのマッパーも自分のコンテキストの表だけを使う() throws IOException {
        try (Stream<Path> files = Files.walk(MAPPERS)) {
            List<String> 違反 = files.filter(file -> file.toString().endsWith(".xml"))
                    .flatMap(file -> 他の表(MAPPERS.relativize(file).getName(0).toString(), 読む(file)))
                    .toList();
            assertThat(違反).isEmpty();
        }
    }

    @Test
    void 他のコンテキストの表を読む_SQL_は違反になる() {
        String sql = "SELECT \"ID\" FROM \"店頭販売データ\"";

        assertThat(他の表("sales", sql)).containsExactly("sales が 店頭販売データ を使っています");
    }

    @Test
    void 前半が重なる表は_いちばん長い前半の持ち主で決める() {
        assertThat(他の表("product", "SELECT 1 FROM \"商品企画データ\""))
                .containsExactly("product が 商品企画データ を使っています");
        assertThat(他の表("productplan", "SELECT 1 FROM \"商品企画データ\"")).isEmpty();
        assertThat(他の表("product", "SELECT 1 FROM \"商品データ\"")).isEmpty();
    }

    private static Stream<String> 他の表(String コンテキスト, String sql) {
        return 表.matcher(sql).results()
                .map(match -> match.group(1))
                .filter(名前 -> !コンテキスト.equals(持ち主の名前(名前)))
                .map(名前 -> コンテキスト + " が " + 名前 + " を使っています")
                .distinct();
    }

    /** いちばん長く一致した前半の持ち主。「商品」と「商品企画」のように、前半が重なる表を取り違えない。 */
    private static String 持ち主の名前(String 表名) {
        return 持ち主.entrySet().stream()
                .filter(entry -> 表名.startsWith(entry.getKey()))
                .max(java.util.Comparator.comparingInt(entry -> entry.getKey().length()))
                .map(Map.Entry::getValue)
                .orElse("");
    }

    private static String 読む(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
