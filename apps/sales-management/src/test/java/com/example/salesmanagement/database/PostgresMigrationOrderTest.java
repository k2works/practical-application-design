package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * 適用済みの最新より古い版の移行を、後から足しても、流せる（IT14 の退行を防ぐ。IT16 Bolt 70-1）。
 * `SalesDatabase.migrate` の `outOfOrder(true)` が、設定の書き方の誤りなどで効かなくなると、
 * 履歴から古い版の 1 行を消して流し直すテストだけが、後から版が足されたときに壊れる。ここで、直接確かめる。
 */
@Tag("postgres")
class PostgresMigrationOrderTest {

    @TempDir
    Path 追加の移行;

    @Test
    void 適用済みの最新より古い版の移行を後から足しても_流せる() throws Exception {
        String url = SalesDatabase.専用のDB("migration_order");
        Files.writeString(追加の移行.resolve("V20261214100150__add_marker.sql"), "CREATE TABLE \"順序の確認\" (\"ID\" INT);\n");

        SalesDatabase.migrate(url, List.of("filesystem:" + 追加の移行));

        assertThat(SalesDatabase.成功した移行の件数(url, "20261214100150")).isEqualTo(1);
    }
}
