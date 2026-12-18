package com.example.salesmanagement.sales.datasource;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.sales.domain.十一位以下の集計;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.sales.domain.顧客別の購入実績;
import com.example.salesmanagement.sales.domain.顧客別の購入実績の一覧;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.shared.顧客番号;
import com.example.salesmanagement.testsupport.販売の仕込み;
import com.example.salesmanagement.testsupport.重ならない日付;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/**
 * 顧客別の購入実績の上位（US-21、Bolt 58-2）の SQL。購入金額の大きい順、同額なら回数の多い順、さらに同じなら顧客番号の順。
 * 購入金額が 0 以下の顧客は出さない。期間は、テストごとに固有にして、母集団を固定する（T53）。
 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 売上の顧客別実績Test {

    @Autowired
    private 売上リポジトリ 売上;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 販売が1件もない期間は空() {
        assertThat(上位(LocalDate.of(2043, 1, 1)).空である()).isTrue();
    }

    @Test
    void 匿名の販売だけなら空() {
        LocalDate 日 = LocalDate.of(2043, 2, 3);
        販売の仕込み.仕込む(jdbc, 商品を登録する(), 日.atTime(10, 0));

        assertThat(上位(日).空である()).isTrue();
    }

    @Test
    void 購入金額の大きい順に並ぶ() {
        LocalDate 日 = LocalDate.of(2043, 3, 3);
        String 商品 = 商品を登録する();
        String 少ない = 顧客を登録する();
        String 多い = 顧客を登録する();
        仕込む(商品, 日, 少ない);
        仕込む(商品, 日, 多い);
        仕込む(商品, 日, 多い);

        assertThat(上位(日)).containsExactly(
                new 顧客別の購入実績(new 顧客番号(多い), 1728, 2),
                new 顧客別の購入実績(new 顧客番号(少ない), 864, 1));
    }

    @Test
    void 同額なら回数の多い順() {
        LocalDate 日 = LocalDate.of(2043, 4, 3);
        String 商品 = 商品を登録する();
        String 一回 = 顧客を登録する();
        String 二回 = 顧客を登録する();
        金額を変えて仕込む(商品, 日, 一回, 864);
        金額を変えて仕込む(商品, 日, 二回, 432);
        金額を変えて仕込む(商品, 日, 二回, 432);

        assertThat(上位(日)).extracting(実績 -> 実績.顧客().値()).containsExactly(二回, 一回);
    }

    @Test
    void 同額で同じ回数なら顧客番号の順_入れた順ではない() {
        LocalDate 日 = LocalDate.of(2043, 5, 3);
        String 商品 = 商品を登録する();
        String 先 = 顧客を登録する();
        String 後 = 顧客を登録する();
        仕込む(商品, 日, 後);
        仕込む(商品, 日, 先);

        assertThat(上位(日)).extracting(実績 -> 実績.顧客().値()).containsExactly(先, 後);
    }

    @Test
    void 顧客が11人いても上位10人だけ() {
        LocalDate 日 = LocalDate.of(2043, 6, 3);
        String 商品 = 商品を登録する();
        List<String> 顧客 = IntStream.range(0, 11).mapToObj(番 -> 顧客を登録する()).toList();
        顧客.forEach(番号 -> 仕込む(商品, 日, 番号));

        assertThat(上位(日).stream().count()).isEqualTo(顧客別の購入実績の一覧.上位の件数);
    }

    @Test
    void 同じ期間の内で取り消した顧客は出ない() {
        LocalDate 日 = LocalDate.of(2043, 7, 3);
        String 商品 = 商品を登録する();
        String 顧客 = 顧客を登録する();
        取り消す(仕込む(商品, 日, 顧客), 日);

        assertThat(上位(日).空である()).isTrue();
    }

    @Test
    void 期間の前の販売を期間の内で取り消した顧客は出ない() {
        LocalDate 販売日 = LocalDate.of(2043, 8, 31);
        LocalDate 取消日 = LocalDate.of(2043, 9, 1);
        String 商品 = 商品を登録する();
        取り消す(仕込む(商品, 販売日, 顧客を登録する()), 取消日);

        assertThat(上位(取消日).空である()).isTrue();
    }

    @Test
    void 期間の端は含め_前日と翌日は含めない() {
        String 商品 = 商品を登録する();
        String 顧客 = 顧客を登録する();
        仕込む(商品, LocalDate.of(2043, 9, 30), 顧客);
        仕込む(商品, LocalDate.of(2043, 10, 1), 顧客);
        仕込む(商品, LocalDate.of(2043, 10, 7), 顧客);
        仕込む(商品, LocalDate.of(2043, 10, 8), 顧客);

        顧客別の購入実績の一覧 一覧 = 売上.直営小売の顧客別の上位(集計期間.任意(LocalDate.of(2043, 10, 1), LocalDate.of(2043, 10, 7)));

        assertThat(一覧).containsExactly(new 顧客別の購入実績(new 顧客番号(顧客), 1728, 2));
    }

    @Test
    void 紐づけた顧客がいない期間は11位以下もない() {
        十一位以下の集計 集計 = 十一位以下(LocalDate.of(2043, 11, 1));

        assertThat(集計.あるか()).isFalse();
        assertThat(集計.人数()).isZero();
        assertThat(集計.合計金額()).isZero();
    }

    @Test
    void ちょうど10人なら11位以下はない() {
        LocalDate 日 = LocalDate.of(2043, 11, 3);
        String 商品 = 商品を登録する();
        顧客を登録して仕込む(商品, 日, 顧客別の購入実績の一覧.上位の件数);

        assertThat(十一位以下(日).あるか()).isFalse();
    }

    @Test
    void 顧客が11人なら11位の1人と金額が出る() {
        LocalDate 日 = LocalDate.of(2043, 11, 4);
        String 商品 = 商品を登録する();
        顧客を登録して仕込む(商品, 日, 顧客別の購入実績の一覧.上位の件数 + 1);

        十一位以下の集計 集計 = 十一位以下(日);

        assertThat(集計.人数()).isEqualTo(1);
        assertThat(集計.合計金額()).isEqualTo(864);
    }

    @Test
    void 顧客が12人なら11位と12位の合計が出る() {
        LocalDate 日 = LocalDate.of(2043, 11, 5);
        String 商品 = 商品を登録する();
        顧客を登録して仕込む(商品, 日, 顧客別の購入実績の一覧.上位の件数);
        金額を変えて仕込む(商品, 日, 顧客を登録する(), 200);
        金額を変えて仕込む(商品, 日, 顧客を登録する(), 100);

        十一位以下の集計 集計 = 十一位以下(日);

        assertThat(集計.人数()).isEqualTo(2);
        assertThat(集計.合計金額()).isEqualTo(300);
    }

    @Test
    void 十一位以下の購入回数は_顧客ごとの回数を足す() {
        LocalDate 日 = LocalDate.of(2043, 11, 9);
        String 商品 = 商品を登録する();
        顧客を登録して仕込む(商品, 日, 顧客別の購入実績の一覧.上位の件数);
        金額を変えて仕込む(商品, 日, 顧客を登録する(), 200);
        String 二回の顧客 = 顧客を登録する();
        金額を変えて仕込む(商品, 日, 二回の顧客, 50);
        金額を変えて仕込む(商品, 日, 二回の顧客, 50);

        assertThat(十一位以下(日)).isEqualTo(new 十一位以下の集計(2, 300, 3));
    }
    @Test
    void 同額が10位と11位にまたがっても_上位と11位以下で顧客が重ならず欠けない() {
        LocalDate 日 = LocalDate.of(2043, 11, 6);
        String 商品 = 商品を登録する();
        List<String> 同額の顧客 = IntStream.range(0, 顧客別の購入実績の一覧.上位の件数 + 1)
                .mapToObj(番 -> 顧客を登録する())
                .sorted()
                .toList();
        同額の顧客.forEach(顧客 -> 仕込む(商品, 日, 顧客));
        金額を変えて仕込む(商品, 日, 顧客を登録する(), 100);

        十一位以下の集計 以下 = 十一位以下(日);

        assertThat(上位(日)).extracting(実績 -> 実績.顧客().値())
                .containsExactlyElementsOf(同額の顧客.subList(0, 顧客別の購入実績の一覧.上位の件数));
        assertThat(以下).isEqualTo(new 十一位以下の集計(2, 864 + 100, 2));
    }

    @Test
    void 取り消して0円以下になった顧客は11位以下に数えない() {
        LocalDate 日 = LocalDate.of(2043, 11, 7);
        String 商品 = 商品を登録する();
        顧客を登録して仕込む(商品, 日, 顧客別の購入実績の一覧.上位の件数);
        取り消す(仕込む(商品, 日, 顧客を登録する()), 日);

        assertThat(十一位以下(日).あるか()).isFalse();
    }

    @Test
    void 期間の前の販売を期間の内で取り消して_購入回数が負になっても_11位以下を数えられる() {
        LocalDate 日 = LocalDate.of(2043, 12, 2);
        String 商品 = 商品を登録する();
        IntStream.range(0, 顧客別の購入実績の一覧.上位の件数)
                .forEach(番 -> 金額を変えて仕込む(商品, 日, 顧客を登録する(), 5000));
        String 顧客 = 顧客を登録する();
        金額を変えて仕込む(商品, 日, 顧客, 3000);
        取り消す(仕込む(商品, 日.minusDays(10), 顧客), 日);
        取り消す(仕込む(商品, 日.minusDays(10), 顧客), 日);

        // 金額は 3,000 - 864 - 864 = 1,272（0 より大きい）。回数は、今期の 1 回と、取消の 2 回を引いて -1
        assertThat(十一位以下(日)).isEqualTo(new 十一位以下の集計(1, 1272, -1));
    }

    @Test
    void 期間の前の販売を期間の内で取り消した顧客は_表にも計にも入らず_紐づけ率の分子には入る_計のほうが大きい() {
        LocalDate 日 = LocalDate.of(2043, 11, 20);
        String 商品 = 商品を登録する();
        仕込む(商品, 日, 顧客を登録する());
        取り消す(仕込む(商品, 日.minusDays(10), 顧客を登録する()), 日);

        顧客別の購入実績の一覧 表 = 上位(日);
        long 表の計 = 表.stream().mapToLong(顧客別の購入実績::購入金額).sum();

        // 表に出るのは、普通の顧客の 864 円。取消だけの顧客は金額が 0 以下なので出ない。紐づけ率の分子は、取消の -864 円も足すので 0 円
        assertThat(表の計).isEqualTo(864);
        assertThat(売上.直営小売の顧客紐づけ(集計期間.日(日)).紐づけた金額()).isZero();
        assertThat(表の計).isGreaterThan(売上.直営小売の顧客紐づけ(集計期間.日(日)).紐づけた金額());
    }

    @Test
    void 匿名の販売は11位以下に数えない() {
        LocalDate 日 = LocalDate.of(2043, 11, 8);
        String 商品 = 商品を登録する();
        顧客を登録して仕込む(商品, 日, 顧客別の購入実績の一覧.上位の件数);
        販売の仕込み.仕込む(jdbc, 商品, 日.atTime(11, 0));

        assertThat(十一位以下(日).あるか()).isFalse();
    }

    @Test
    void 紐づけた顧客がいない期間は_2回以上購入した顧客もいない() {
        assertThat(繰り返し購入の人数(重ならない日付.次())).isZero();
    }

    @Test
    void ちょうど2回の顧客は数え_1回の顧客は数えない() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        String 二回 = 顧客を登録する();
        仕込む(商品, 日, 二回);
        仕込む(商品, 日, 二回);
        仕込む(商品, 日, 顧客を登録する());

        assertThat(繰り返し購入の人数(日)).isEqualTo(1);
    }

    @Test
    void ちょうど2回でなく_3回の顧客も数える() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        String 三回 = 顧客を登録する();
        仕込む(商品, 日, 三回);
        仕込む(商品, 日, 三回);
        仕込む(商品, 日, 三回);

        assertThat(繰り返し購入の人数(日)).isEqualTo(1);
    }

    @Test
    void 違う日の2回も_同じ日の2回も_2回と数える() {
        String 商品 = 商品を登録する();
        String 別の日 = 顧客を登録する();
        String 同じ日 = 顧客を登録する();
        LocalDate 初日 = 重ならない日付.次();
        LocalDate 翌日 = 初日.plusDays(1);
        仕込む(商品, 初日, 別の日);
        仕込む(商品, 翌日, 別の日);
        仕込む(商品, 翌日, 同じ日);
        仕込む(商品, 翌日, 同じ日);

        assertThat(売上.直営小売の表の顧客の内訳(集計期間.任意(初日, 翌日)).二回以上())
                .isEqualTo(2);
    }

    @Test
    void 上位10人と11位以下の両方の2回以上を数える() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        IntStream.range(0, 顧客別の購入実績の一覧.上位の件数 + 2).mapToObj(番 -> 顧客を登録する()).forEach(顧客 -> {
            仕込む(商品, 日, 顧客);
            仕込む(商品, 日, 顧客);
        });

        assertThat(繰り返し購入の人数(日)).isEqualTo(顧客別の購入実績の一覧.上位の件数 + 2);
    }

    @Test
    void 期間の前の販売を期間の内で取り消して_購入回数が負になった顧客は数えない() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        String 顧客 = 顧客を登録する();
        金額を変えて仕込む(商品, 日, 顧客, 3000);
        取り消す(仕込む(商品, 日.minusDays(10), 顧客), 日);
        取り消す(仕込む(商品, 日.minusDays(10), 顧客), 日);

        // 金額は 1,272（0 より大きい）で表に出るが、回数は 1 - 2 = -1
        assertThat(上位(日)).containsExactly(new 顧客別の購入実績(new 顧客番号(顧客), 1272, -1));
        assertThat(繰り返し購入の人数(日)).isZero();
    }

    @Test
    void 取り消して0円以下になった顧客は数えない() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        String 顧客 = 顧客を登録する();
        // 期間の前の 5,000 円の販売を、期間の内で取り消し、期間の内に 100 円を 3 回買う。金額は 300 - 5,000 < 0、回数は 3 - 1 = 2
        取り消す(金額を変えて仕込む(商品, 日.minusDays(10), 顧客, 5000), 日);
        IntStream.range(0, 3).forEach(番 -> 金額を変えて仕込む(商品, 日, 顧客, 100));

        assertThat(上位(日).空である()).isTrue();
        assertThat(繰り返し購入の人数(日)).isZero();
    }

    @Test
    void 匿名の販売は数えない() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        販売の仕込み.仕込む(jdbc, 商品, 日.atTime(11, 0));
        販売の仕込み.仕込む(jdbc, 商品, 日.atTime(12, 0));

        assertThat(繰り返し購入の人数(日)).isZero();
    }

    @Test
    void 期間の中に初めて購入した顧客だけを数える() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        仕込む(商品, 日, 顧客を登録する());
        仕込む(商品, 日, 顧客を登録する());
        String 前にもある = 顧客を登録する();
        仕込む(商品, 日.minusDays(1), 前にもある);
        仕込む(商品, 日, 前にもある);

        assertThat(初めて購入した人数(日)).isEqualTo(2);
    }

    @Test
    void 期間の初日に初めて購入した顧客は数え_終了日の翌日の購入は数えない() {
        LocalDate 開始 = 重ならない日付.次();
        LocalDate 終了 = 開始.plusDays(2);
        String 商品 = 商品を登録する();
        仕込む(商品, 開始, 顧客を登録する());
        仕込む(商品, 終了.plusDays(1), 顧客を登録する());

        assertThat(売上.直営小売の表の顧客の内訳(集計期間.任意(開始, 終了)).初めて()).isEqualTo(1);
    }

    @Test
    void 期間の中に2回購入した初めての顧客は_1人と数える() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        String 顧客 = 顧客を登録する();
        仕込む(商品, 日, 顧客);
        仕込む(商品, 日, 顧客);

        assertThat(初めて購入した人数(日)).isEqualTo(1);
    }

    @Test
    void 期間の前の販売を期間の内で取り消した顧客は_初めてではない() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        String 顧客 = 顧客を登録する();
        金額を変えて仕込む(商品, 日, 顧客, 3000);
        取り消す(仕込む(商品, 日.minusDays(10), 顧客), 日);

        assertThat(上位(日).空である()).isFalse();
        assertThat(初めて購入した人数(日)).isZero();
    }

    @Test
    void 期間の前の販売がすべて取り消されていても_期間の前に購入があった顧客は初めてではない() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        String 顧客 = 顧客を登録する();
        取り消す(仕込む(商品, 日.minusDays(10), 顧客), 日.minusDays(9));
        仕込む(商品, 日, 顧客);

        assertThat(初めて購入した人数(日)).isZero();
    }

    @Test
    void 取り消して0円以下になった顧客と匿名の販売は_初めてとして数えない() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        取り消す(仕込む(商品, 日, 顧客を登録する()), 日);
        販売の仕込み.仕込む(jdbc, 商品, 日.atTime(11, 0));

        assertThat(初めて購入した人数(日)).isZero();
    }

    @Test
    void 期間の前に卸売の売上だけがある顧客は_直営小売では初めて() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        String 顧客 = 顧客を登録する();
        String 卸売 = 仕込む(商品, 日.minusDays(1), 顧客);
        販売の仕込み.卸売にする(jdbc, 卸売);
        仕込む(商品, 日, 顧客);

        assertThat(初めて購入した人数(日)).isEqualTo(1);
    }

    @Test
    void 期間の前に2回買った顧客が_期間に2回買っても_2回以上の1人と数える() {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        String 顧客 = 顧客を登録する();
        仕込む(商品, 日.minusDays(2), 顧客);
        仕込む(商品, 日.minusDays(1), 顧客);
        仕込む(商品, 日, 顧客);
        仕込む(商品, 日, 顧客);

        assertThat(繰り返し購入の人数(日)).isEqualTo(1);
        assertThat(初めて購入した人数(日)).isZero();
    }

    private long 初めて購入した人数(LocalDate 日) {
        return 売上.直営小売の表の顧客の内訳(集計期間.日(日)).初めて();
    }

    private long 繰り返し購入の人数(LocalDate 日) {
        return 売上.直営小売の表の顧客の内訳(集計期間.日(日)).二回以上();
    }

    private 十一位以下の集計 十一位以下(LocalDate 日) {
        return 売上.直営小売の顧客別の十一位以下(集計期間.日(日));
    }

    private void 顧客を登録して仕込む(String 商品, LocalDate 日, int 人数) {
        IntStream.range(0, 人数).forEach(番 -> 仕込む(商品, 日, 顧客を登録する()));
    }

    private 顧客別の購入実績の一覧 上位(LocalDate 日) {
        return 売上.直営小売の顧客別の上位(集計期間.日(日));
    }

    private String 仕込む(String 商品, LocalDate 日, String 顧客) {
        return 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 顧客);
    }

    /** 売上の合計を、指定した金額に差し替える（仕込みは、いつも 864 円）。差し替えは、期間と顧客で絞る。 */
    private String 金額を変えて仕込む(String 商品, LocalDate 日, String 顧客, long 売上合計) {
        String 販売 = 仕込む(商品, 日, 顧客);
        jdbc.update("UPDATE \"売上データ\" SET \"売上合計\" = ? WHERE \"売上番号\" = ?", 売上合計, "S-" + 販売.substring(3));
        return 販売;
    }

    private void 取り消す(String 販売番号, LocalDate 取消日) {
        long 販売ID = Objects.requireNonNull(jdbc.queryForObject(
                "SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?", Long.class, 販売番号));
        売上.打ち消す(販売ID, 取消日, "EMP-002");
    }

    private String 顧客を登録する() {
        return 顧客登録.登録する(new 顧客名("別実績 " + UUID.randomUUID().toString().substring(0, 8)),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号().値();
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("別実績の商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
