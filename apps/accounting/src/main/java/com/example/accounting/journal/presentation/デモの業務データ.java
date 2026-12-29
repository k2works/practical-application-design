package com.example.accounting.journal.presentation;

import static com.example.accounting.master.domain.貸借区分.借方;
import static com.example.accounting.master.domain.貸借区分.貸方;

import com.example.accounting.master.domain.取引先区分;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.master.domain.貸借区分;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * デモの業務データ。
 * 基礎化粧品・サプリメントの会社（D 社）の、2026 年 4 月から 12 月までの記帳を再現する。
 * 取引先、製品の名前は、実在のものを使わない。金額は 10,000 円単位で、消費税 10 % が 1 円未満にならない。
 *
 * <p>税区分は、データモデル 14 章の仮の値（10 課税売上 10 %、11 課税仕入 10 %、20 不課税、99 対象外）を使う。
 */
final class デモの業務データ {

    /** 最初の会計年度の開始日。2027 年 3 月期にあたる。 */
    static final LocalDate 最初の年度の開始日 = LocalDate.of(2026, 4, 1);

    /** 次の会計年度の開始日。今日が翌年度に入っても、仕訳を入力できるようにする。 */
    static final LocalDate 次の年度の開始日 = LocalDate.of(2027, 4, 1);

    private static final String 課税売上 = "10";
    private static final String 課税仕入 = "11";
    private static final String 不課税 = "20";
    private static final String 対象外 = "99";

    private static final String 取り扱い店 = "C-001";
    private static final String 仕入先 = "S-001";

    private static final int 月の数 = 9;
    private static final long 給与の総額 = 4_200_000;
    private static final long 給与の天引き = 600_000;
    private static final long 家賃 = 800_000;
    private static final long 研究開発費 = 900_000;
    private static final long 設備の購入額 = 2_200_000;

    private static final long[] 卸売上 = {
        10_300_000, 10_800_000, 11_300_000, 11_000_000, 11_800_000, 12_600_000, 12_200_000, 12_400_000, 15_400_000};
    private static final long[] 通販売上 = {
        2_100_000, 2_250_000, 2_400_000, 2_380_000, 2_560_000, 2_700_000, 2_650_000, 2_820_000, 3_300_000};
    private static final long[] 原材料の仕入 = {
        2_600_000, 2_700_000, 2_900_000, 2_800_000, 3_000_000, 3_200_000, 3_100_000, 3_200_000, 3_900_000};
    private static final long[] 外注加工費 = {
        1_100_000, 1_150_000, 1_200_000, 1_180_000, 1_250_000, 1_300_000, 1_280_000, 1_320_000, 1_500_000};
    private static final long[] 広告宣伝費 = {
        900_000, 1_100_000, 1_000_000, 1_400_000, 1_200_000, 1_000_000, 1_300_000, 1_500_000, 2_000_000};
    private static final long[] 荷造運賃 = {
        380_000, 400_000, 430_000, 420_000, 450_000, 480_000, 470_000, 500_000, 620_000};

    private デモの業務データ() {
    }

    /** 登録する勘定科目。 */
    record 科目(String コード, String 名称, 取引要素区分 区分, Optional<費用区分> 費用の区分) {
    }

    /** 仕訳の 1 行。借方か貸方の 1 件。取引先がなければ空にする。 */
    record 行(貸借区分 側, String 科目のコード, long 円, String 税区分, String 取引先) {

        行 相手(String コード) {
            return new 行(側, 科目のコード, 円, 税区分, コード);
        }
    }

    /** 登録する取引先。 */
    record 相手先(String コード, String 名称, 取引先区分 区分) {
    }

    /** 記帳する 1 件の取引。 */
    record 取引(LocalDate 日付, String 摘要, List<行> 行) {
    }

    static List<科目> 科目の一覧() {
        return List.of(
                資産("11110", "現金"), 資産("11120", "普通預金"), 資産("11410", "売掛金"),
                資産("11510", "製品"), 資産("11520", "原材料"), 資産("11910", "仮払消費税"),
                資産("12110", "工具器具備品"),
                負債("21110", "買掛金"), 負債("21210", "未払金"), 負債("21310", "預り金"),
                負債("21510", "仮受消費税"),
                純資産("31110", "資本金"), 純資産("31510", "繰越利益剰余金"),
                収益("41110", "売上高"), 収益("41120", "通販売上高"), 収益("71110", "受取利息"),
                費用("51110", "原材料費", 費用区分.変動費), 費用("51120", "外注加工費", 費用区分.変動費),
                費用("61110", "給与手当", 費用区分.固定費), 費用("61210", "地代家賃", 費用区分.固定費),
                費用("61310", "広告宣伝費", 費用区分.固定費), 費用("61410", "荷造運賃", 費用区分.変動費),
                費用("61510", "研究開発費", 費用区分.固定費), 費用("81110", "支払利息", 費用区分.対象外));
    }

    /** 売掛金と買掛金の相手。名前は実在のものを使わない。 */
    static List<相手先> 取引先の一覧() {
        return List.of(
                new 相手先(取り扱い店, "見本の取り扱い店", 取引先区分.取り扱い店),
                new 相手先(仕入先, "見本の原料仕入先", 取引先区分.仕入先));
    }

    /** 取引先が必須の科目。売掛金と買掛金。 */
    static boolean 取引先が必須(String コード) {
        return "11410".equals(コード) || "21110".equals(コード);
    }

    /** 業務の流れの順に並べた取引。起票日の順ではない。 */
    static List<取引> 取引の一覧() {
        List<取引> 一覧 = new ArrayList<>(臨時の取引());
        IntStream.range(0, 月の数).forEach(月 -> 一覧.addAll(毎月の取引(月)));
        return 一覧;
    }

    /** 最初の年度の期首残高（資本金と、預金・製品・原材料）。仕訳ではなく、期首残高として登録する。 */
    static List<行> 期首残高() {
        return List.of(
                借(11120, 18_000_000, 対象外), 借(11510, 4_000_000, 対象外),
                借(11520, 2_500_000, 対象外), 借(11110, 500_000, 対象外),
                貸(31110, 20_000_000, 対象外), 貸(31510, 5_000_000, 対象外));
    }

    private static List<取引> 臨時の取引() {
        return List.of(
                new 取引(LocalDate.of(2026, 4, 5), "小口現金の引き出し", List.of(
                        借(11110, 200_000, 対象外), 貸(11120, 200_000, 対象外))),
                new 取引(LocalDate.of(2026, 9, 15), "製造設備（充填機）の購入、代金は翌月払い", List.of(
                        借(12110, 設備の購入額, 課税仕入), 借(11910, 税(設備の購入額), 対象外),
                        貸(21210, 設備の購入額 + 税(設備の購入額), 対象外))),
                new 取引(LocalDate.of(2026, 10, 31), "製造設備（充填機）の代金の支払い", List.of(
                        借(21210, 設備の購入額 + 税(設備の購入額), 対象外),
                        貸(11120, 設備の購入額 + 税(設備の購入額), 対象外))));
    }

    /** 月は 0 が 4 月。前の月の取引の決済は、2 か月目から始まる。 */
    private static List<取引> 毎月の取引(int 月) {
        YearMonth 年月 = YearMonth.from(最初の年度の開始日).plusMonths(月);
        List<取引> 一覧 = new ArrayList<>(売上と仕入(年月, 月));
        一覧.addAll(給与と経費(年月, 月));
        if (月 > 0) {
            一覧.addAll(前の月の決済(年月, 月));
        }
        return 一覧;
    }

    private static List<取引> 売上と仕入(YearMonth 年月, int 月) {
        int 表示の月 = 年月.getMonthValue();
        return List.of(
                通販の売上(年月, 表示の月, 通販売上[月]),
                卸の売上(年月, 表示の月, 卸売上[月]),
                仕入(年月.atDay(10), 表示の月 + " 月分の独自原料・容器の仕入", 51110, 原材料の仕入[月]),
                仕入(年月.atDay(20), 表示の月 + " 月分の充填・包装の外注加工", 51120, 外注加工費[月]));
    }

    private static List<取引> 給与と経費(YearMonth 年月, int 月) {
        int 表示の月 = 年月.getMonthValue();
        return List.of(
                給与(年月, 表示の月),
                経費を現金同等で払う(年月.atEndOfMonth(), 表示の月 + " 月分の事務所・倉庫の家賃", 61210, 家賃),
                経費を現金同等で払う(年月.atDay(25), 表示の月 + " 月分の研究開発費（独自原料の研究）", 61510, 研究開発費),
                未払いの経費(年月.atDay(20), 表示の月 + " 月分の広告宣伝費（カード払い）", 61310, 広告宣伝費[月]),
                未払いの経費(年月.atEndOfMonth(), 表示の月 + " 月分の荷造運賃（通販の配送）", 61410, 荷造運賃[月]));
    }

    private static 取引 通販の売上(YearMonth 年月, int 表示の月, long 税抜) {
        return new 取引(年月.atDay(15), 表示の月 + " 月分の通販・定期購買の売上（決済代行からの入金）", List.of(
                借(11120, 税抜 + 税(税抜), 対象外), 貸(41120, 税抜, 課税売上), 貸(21510, 税(税抜), 対象外)));
    }

    private static 取引 卸の売上(YearMonth 年月, int 表示の月, long 税抜) {
        return new 取引(年月.atEndOfMonth(), 表示の月 + " 月分の取り扱い店・百貨店・ドラッグストアへの卸売上", List.of(
                借(11410, 税抜 + 税(税抜), 対象外).相手(取り扱い店), 貸(41110, 税抜, 課税売上), 貸(21510, 税(税抜), 対象外)));
    }

    private static 取引 仕入(LocalDate 日付, String 摘要, int 科目, long 税抜) {
        return new 取引(日付, 摘要, List.of(
                借(科目, 税抜, 課税仕入), 借(11910, 税(税抜), 対象外), 貸(21110, 税抜 + 税(税抜), 対象外).相手(仕入先)));
    }

    private static 取引 給与(YearMonth 年月, int 表示の月) {
        return new 取引(年月.atDay(25), 表示の月 + " 月分の給与（社会保険料・源泉所得税を預かる）", List.of(
                借(61110, 給与の総額, 不課税),
                貸(11120, 給与の総額 - 給与の天引き, 対象外), 貸(21310, 給与の天引き, 対象外)));
    }

    private static 取引 経費を現金同等で払う(LocalDate 日付, String 摘要, int 科目, long 税抜) {
        return new 取引(日付, 摘要, List.of(
                借(科目, 税抜, 課税仕入), 借(11910, 税(税抜), 対象外), 貸(11120, 税抜 + 税(税抜), 対象外)));
    }

    private static 取引 未払いの経費(LocalDate 日付, String 摘要, int 科目, long 税抜) {
        return new 取引(日付, 摘要, List.of(
                借(科目, 税抜, 課税仕入), 借(11910, 税(税抜), 対象外), 貸(21210, 税抜 + 税(税抜), 対象外)));
    }

    /** 前の月の売掛金の回収、買掛金の支払い、預り金の納付、未払金の支払い。 */
    private static List<取引> 前の月の決済(YearMonth 年月, int 月) {
        int 前 = 月 - 1;
        long 回収 = 卸売上[前] + 税(卸売上[前]);
        long 買掛 = 原材料の仕入[前] + 税(原材料の仕入[前]) + 外注加工費[前] + 税(外注加工費[前]);
        long 未払 = 広告宣伝費[前] + 税(広告宣伝費[前]) + 荷造運賃[前] + 税(荷造運賃[前]);
        int 前の月 = 年月.minusMonths(1).getMonthValue();
        return List.of(
                new 取引(年月.atDay(10), 前の月 + " 月分の給与から預かった社会保険料・源泉所得税の納付", List.of(
                        借(21310, 給与の天引き, 対象外), 貸(11120, 給与の天引き, 対象外))),
                new 取引(年月.atDay(25), 前の月 + " 月分の卸売上の入金", List.of(
                        借(11120, 回収, 対象外), 貸(11410, 回収, 対象外).相手(取り扱い店))),
                new 取引(年月.atDay(27), 前の月 + " 月分のカード利用額の引き落とし", List.of(
                        借(21210, 未払, 対象外), 貸(11120, 未払, 対象外))),
                new 取引(年月.atEndOfMonth(), 前の月 + " 月分の仕入・外注加工費の支払い", List.of(
                        借(21110, 買掛, 対象外).相手(仕入先), 貸(11120, 買掛, 対象外))));
    }

    /** 消費税 10 %。税抜は 10 円単位で渡す。 */
    private static long 税(long 税抜) {
        return 税抜 / 10;
    }

    private static 行 借(int 科目, long 円, String 税区分) {
        return new 行(借方, String.valueOf(科目), 円, 税区分, "");
    }

    private static 行 貸(int 科目, long 円, String 税区分) {
        return new 行(貸方, String.valueOf(科目), 円, 税区分, "");
    }

    private static 科目 資産(String コード, String 名称) {
        return new 科目(コード, 名称, 取引要素区分.資産, Optional.empty());
    }

    private static 科目 負債(String コード, String 名称) {
        return new 科目(コード, 名称, 取引要素区分.負債, Optional.empty());
    }

    private static 科目 純資産(String コード, String 名称) {
        return new 科目(コード, 名称, 取引要素区分.純資産, Optional.empty());
    }

    private static 科目 収益(String コード, String 名称) {
        return new 科目(コード, 名称, 取引要素区分.収益, Optional.empty());
    }

    private static 科目 費用(String コード, String 名称, 費用区分 区分) {
        return new 科目(コード, 名称, 取引要素区分.費用, Optional.of(区分));
    }
}
