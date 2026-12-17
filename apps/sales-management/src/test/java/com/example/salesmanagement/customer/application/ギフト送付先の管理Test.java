package com.example.salesmanagement.customer.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.customer.domain.ギフト送付先;
import com.example.salesmanagement.customer.domain.ギフト送付先の集まり;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.住所;
import com.example.salesmanagement.customer.domain.宛名;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.salesmanagement.security.presentation.利用者の準備;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** ギフト送付先を足す・直す・無効にする（US-10）。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("staff")
class ギフト送付先の管理Test {

    @Autowired
    private 顧客の登録 登録;

    @Autowired
    private ギフト送付先の管理 管理;

    @Autowired
    private ギフト送付先の照会 照会;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 足すと番号が1から付き一覧に出る() {
        顧客番号 顧客 = 顧客を登録する();

        管理.足す(顧客, 送付先("山田 花子", "東京都千代田区1-1"));
        管理.足す(顧客, 送付先("山田 太郎", "大阪府大阪市2-2"));

        List<ギフト送付先> 一覧 = 照会.開く(顧客).有効なもの().全部();
        assertThat(一覧).extracting(ギフト送付先::番号).containsExactly(1, 2);
        assertThat(一覧.get(0).宛名().値()).isEqualTo("山田 花子");
    }

    @Test
    void 直すと内容が変わる() {
        顧客番号 顧客 = 顧客を登録する();
        管理.足す(顧客, 送付先("旧 宛名", "旧住所"));

        管理.直す(顧客, 1, 送付先("新 宛名", "新住所"));

        ギフト送付先 直した = 照会.開く(顧客).有効なもの().全部().get(0);
        assertThat(直した.宛名().値()).isEqualTo("新 宛名");
        assertThat(直した.住所().値()).isEqualTo("新住所");
    }

    @Test
    void 無効にすると一覧から消え件数に数えない() {
        顧客番号 顧客 = 顧客を登録する();
        管理.足す(顧客, 送付先("無効にする", "住所"));

        管理.無効にする(顧客, 1);

        ギフト送付先の集まり 一覧 = 照会.開く(顧客);
        assertThat(一覧.有効なもの().全部()).isEmpty();
        assertThat(一覧.全部()).hasSize(1);
    }

    @Test
    void 無効にした送付先は直せず番号のない送付先も扱えない() {
        顧客番号 顧客 = 顧客を登録する();
        管理.足す(顧客, 送付先("一件", "住所"));
        管理.無効にする(顧客, 1);
        ギフト送付先 内容 = 送付先("直す", "住所");

        assertThatThrownBy(() -> 管理.直す(顧客, 1, 内容)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 管理.無効にする(顧客, 9)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 有効な送付先が10件あると11件目は断る() {
        顧客番号 顧客 = 顧客を登録する();
        for (int i = 1; i <= 10; i++) {
            管理.足す(顧客, 送付先("宛名" + i, "住所" + i));
        }
        ギフト送付先 十一件目 = 送付先("十一", "住所");

        assertThatThrownBy(() -> 管理.足す(顧客, 十一件目)).hasMessageContaining("10 件まで");

        管理.無効にする(顧客, 1);
        管理.足す(顧客, 十一件目);
        assertThat(照会.開く(顧客).有効な件数()).isEqualTo(10);
    }

    @Test
    void 存在しない顧客には足せない() {
        顧客番号 無い顧客 = new 顧客番号("CST999999");
        ギフト送付先 内容 = 送付先("宛名", "住所");

        assertThatThrownBy(() -> 管理.足す(無い顧客, 内容)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 監査には件数だけが残り個人情報は書かない() {
        顧客番号 顧客 = 顧客を登録する();

        管理.足す(顧客, 送付先("秘密 宛名", "秘密の住所1-2-3"));
        照会.開く(顧客);

        List<String> 備考 = jdbc.queryForList(
                "SELECT COALESCE(\"備考\", '') FROM \"監査ログデータ\" WHERE \"レコードID\" = ?", String.class, 顧客.値());
        assertThat(備考).contains("ギフト送付先を登録（有効 1 件）", "ギフト送付先を表示")
                .noneMatch(b -> b.contains("秘密") || b.contains("0312345678"));
    }

    @Test
    void 直す_無効にする_戻すも監査に残り_操作した利用者が分かる() {
        利用者の準備.用意する(jdbc, "staff", "有効", "店舗スタッフ");
        顧客番号 顧客 = 顧客を登録する();
        管理.足す(顧客, 送付先("宛名", "住所"));
        int 番号 = 照会.開く(顧客).有効なもの().全部().get(0).番号();

        管理.直す(顧客, 番号, 送付先("直した宛名", "直した住所"));
        管理.無効にする(顧客, 番号);
        管理.戻す(顧客, 番号);

        List<java.util.Map<String, Object>> 記録 = jdbc.queryForList(
                "SELECT m.\"ログインID\" AS \"ログインID\", COALESCE(a.\"備考\", '') AS \"備考\""
                        + " FROM \"監査ログデータ\" a JOIN \"利用者マスタ\" m ON m.\"利用者ID\" = a.\"利用者ID\""
                        + " WHERE a.\"レコードID\" = ? ORDER BY a.\"ID\"", 顧客.値());
        assertThat(記録).extracting(行 -> 行.get("備考")).contains(
                "ギフト送付先を登録（有効 1 件）", "ギフト送付先を変更（有効 1 件）",
                "ギフト送付先を無効にした（有効 0 件）", "ギフト送付先を戻した（有効 1 件）");
        assertThat(記録).extracting(行 -> 行.get("ログインID")).containsOnly("staff");
    }

    private 顧客番号 顧客を登録する() {
        return 登録.登録する(new 顧客名("送付先 持ち"), new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8))))
                .顧客番号();
    }

    private static ギフト送付先 送付先(String 宛名, String 住所) {
        return new ギフト送付先(0, new 宛名(宛名), new 住所(住所), new 電話番号("0312345678"), true);
    }
}
