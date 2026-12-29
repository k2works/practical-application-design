package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/** 期首残高のデモ項目。端末の用意と片付けは、同じタグの訂正の手順と共有する。 */
public class 期首残高Steps {

    private final IT4の端末 端末の用意;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public 期首残高Steps(IT4の端末 端末の用意) {
        this.端末の用意 = 端末の用意;
    }

    @もし("借方と貸方の合計が違う期首残高を確定する")
    public void 合計が違う期首残高を確定する() {
        端末の用意.会計年度と科目を用意する(Stream.of("売掛金", "仮受消費税"));
        端末の用意.端末().期首残高を確定しようとする("11410 売掛金", 1_000,
                "21510 仮受消費税", 900);
    }

    @ならば("差額と理由が表示され、残高は変わらない")
    public void 差額と理由を確かめる() {
        assertThat(端末の用意.端末().期首残高の差額()).isEqualTo("100");
        assertThat(端末の用意.端末().理由()).contains("貸借が一致していません");
        assertThat(jdbcTemplate.queryForList("SELECT 1 FROM \"月次勘定科目残高\"")).isEmpty();
    }
}
