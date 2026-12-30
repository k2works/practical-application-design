package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import java.time.YearMonth;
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
        端末の用意.端末().期首残高を確定しようとする("11410 売掛金", "1000",
                "21510 仮受消費税", "900");
    }

    @もし("期首残高の金額の欄に、読めない文字を入れて確定する")
    public void 読めない金額で確定しようとする() {
        端末の用意.会計年度と科目を用意する(Stream.of("売掛金", "仮受消費税"));
        端末の用意.端末().期首残高を確定しようとする("11410 売掛金", "1000", "21510 仮受消費税", "千円");
    }

    @ならば("理由が表示され、誤りのある欄が示される")
    public void 誤りの欄を確かめる() {
        assertThat(端末の用意.端末().理由()).contains("2 行目");
        assertThat(端末の用意.端末().誤りの欄()).containsExactly("21510 仮受消費税 の貸方");
    }

    @もし("取引先別の内訳を入れて期首残高を確定し、金額を直して登録し直す")
    public void 内訳を入れて確定し_登録し直す() {
        端末の用意.会計年度と科目を用意する(Stream.of("売掛金", "仮受消費税"));
        端末の用意.端末().取引先を登録する("C-001", "見本の取り扱い店", "取り扱い店");
        jdbcTemplate.update("UPDATE \"勘定科目マスタ\" SET \"取引先必須\" = TRUE WHERE \"勘定科目コード\" = '11410'");
        端末の用意.端末().取引先別の期首残高を入れる("11410 売掛金", 1_000, "C-001", "21510 仮受消費税");
        端末の用意.端末().期首残高を直して登録し直す("11410 売掛金", 2_000, "21510 仮受消費税");
    }

    @ならば("元の期首残高は打ち消され、試算表の開始残高は直した金額になる")
    public void 打ち消しと開始残高を確かめる() {
        assertThat(jdbcTemplate.queryForList(
                "SELECT \"赤伝フラグ\" FROM \"仕訳\" ORDER BY \"ID\"", Integer.class)).containsExactly(0, 1, 0);
        assertThat(端末の用意.端末().試算表の行(YearMonth.of(2027, 4), "11410")).contains("2,000");
    }

    @ならば("差額と理由が表示され、残高は変わらない")
    public void 差額と理由を確かめる() {
        assertThat(端末の用意.端末().期首残高の差額()).isEqualTo("100");
        assertThat(端末の用意.端末().理由()).contains("貸借が一致していません");
        assertThat(jdbcTemplate.queryForList("SELECT 1 FROM \"月次勘定科目残高\"")).isEmpty();
    }
}
