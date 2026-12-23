package com.example.salesmanagement.product.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 商品取込画面Test {

    private static final String 見出し = "商品名,読み,商品区分,販売単位,温度帯,価格,税区分,税率区分,円未満の丸め,規格,原価\r\n";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock 時計;

    private final String 印 = UUID.randomUUID().toString();

    @Test
    void 画面はファイルを選ぶ欄と列の並びを示す() throws Exception {
        mockMvc.perform(get("/products/import"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("type=\"file\"")))
                .andExpect(content().string(Matchers.containsString("商品名,読み,商品区分")));
    }

    @Test
    void 全部の行が正しいと登録して件数を出す() throws Exception {
        読み込む(見出し + 行("ハム") + 行("ベーコン"), StandardCharsets.UTF_8)
                .andExpect(redirectedUrl("/products/import?registered=2"));

        assertThat(登録した件数()).isEqualTo(2);
        mockMvc.perform(get("/products/import?registered=2"))
                .andExpect(content().string(Matchers.containsString("2 件を登録しました")));
    }

    @Test
    void 価格は直営小売の単価になり規格と原価も入る() throws Exception {
        読み込む(見出し + 行("ハム"), StandardCharsets.UTF_8);

        assertThat(jdbc.queryForObject("SELECT \"規格\" || ' ' || CAST(\"標準原価\" AS INTEGER) FROM \"商品マスタ\""
                + " WHERE \"商品名\" = ?", String.class, "ハム" + 印)).isEqualTo("200g 500");
        assertThat(jdbc.queryForList("SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"備考\" LIKE ?",
                String.class, "%商品名: ハム" + 印 + "、%"))
                .containsExactly("CSV 一括登録 2 行目、商品名: ハム" + 印 + "、店頭の単価: 1200 円");
    }

    @Test
    void BOMの付いたUTF8を読む() throws Exception {
        読み込む("\uFEFF" + 見出し + 行("ハム"), StandardCharsets.UTF_8)
                .andExpect(redirectedUrl("/products/import?registered=1"));
    }

    @Test
    void Excelの既定のShiftJISを読む() throws Exception {
        読み込む(見出し + 行("髙菜漬け"), Charset.forName("windows-31j"))
                .andExpect(redirectedUrl("/products/import?registered=1"));

        assertThat(登録した件数()).isEqualTo(1);
    }

    @Test
    void 引用符で囲んだ値はカンマを含められ空の行は読み飛ばす() throws Exception {
        String 行 = "\"ハム, 特選" + 印 + "\",はむ,加工品,個数売り,冷蔵,1200,外税,軽減税率,切り捨て,,\r\n";

        読み込む(見出し + 行 + ",,,,,,,,,,\r\n\r\n", StandardCharsets.UTF_8)
                .andExpect(redirectedUrl("/products/import?registered=1"));
        assertThat(jdbc.queryForList("SELECT \"商品名\" FROM \"商品マスタ\" WHERE \"商品名\" LIKE ?",
                String.class, "%" + 印)).containsExactly("ハム, 特選" + 印);
    }

    @Test
    void 誤りのある行があると行番号と理由を出して何も登録しない() throws Exception {
        読み込む(見出し + 行("ハム") + 行("惣菜").replace("加工品", "総菜"), StandardCharsets.UTF_8)
                .andExpect(status().isOk())
                .andExpect(誤りの行(3, "総菜では冷蔵を選べません"))
                .andExpect(content().string(Matchers.containsString("登録 0 件、誤り 1 件")));

        assertThat(登録した件数()).isZero();
    }

    @Test
    void ギフトセットの行は登録できない() throws Exception {
        読み込む(見出し + 行("ハム") + 行("詰合せ").replace("加工品", "ギフトセット"), StandardCharsets.UTF_8)
                .andExpect(誤りの行(3, "ギフトセットは単品として登録できません"));

        assertThat(登録した件数()).isZero();
    }

    @Test
    void 列の数が違う行は理由を出す() throws Exception {
        読み込む(見出し + "ハム,はむ\r\n", StandardCharsets.UTF_8)
                .andExpect(誤りの行(2, "列の数が 11 ではありません"));
    }

    @Test
    void 見出しの行が違うファイルは読まない() throws Exception {
        読み込む("名前,値段\r\nハム,100\r\n", StandardCharsets.UTF_8)
                .andExpect(content().string(Matchers.containsString("1 行目の見出しが決まった形ではありません")));
    }

    @Test
    void 閉じていない引用符は理由を出す() throws Exception {
        読み込む(見出し + "\"ハム" + 印 + ",はむ\r\n", StandardCharsets.UTF_8)
                .andExpect(content().string(Matchers.containsString("の使い方が正しくありません")));
    }

    @Test
    void 商品の行がないファイルは理由を出す() throws Exception {
        読み込む(見出し, StandardCharsets.UTF_8)
                .andExpect(content().string(Matchers.containsString("商品の行がありません")));
        読み込む("", StandardCharsets.UTF_8)
                .andExpect(content().string(Matchers.containsString("ファイルを選んでください")));
    }

    @Test
    void 千行を超えるファイルは登録しない() throws Exception {
        読み込む(見出し + 行("ハム").repeat(1001), StandardCharsets.UTF_8)
                .andExpect(content().string(Matchers.containsString("商品は 1,000 行までです")));

        assertThat(登録した件数()).isZero();
    }

    @Test
    void 一メガバイトを超えるファイルは読まない() throws Exception {
        読み込む(見出し + "a".repeat(1024 * 1024), StandardCharsets.UTF_8)
                .andExpect(content().string(Matchers.containsString("ファイルは 1 MB までです")));
    }

    @Test
    void 解けない文字コードは理由を出す() throws Exception {
        読み込む(new byte[] {(byte) 0xff, (byte) 0xfe, 0x41, 0x00})
                .andExpect(content().string(Matchers.containsString("UTF-8 か Shift_JIS で保存してください")));
    }

    @Test
    void 商品の管理ができない役割は読み込めない() throws Exception {
        mockMvc.perform(multipart("/products/import")
                        .file(new MockMultipartFile("file", (見出し + 行("ハム")).getBytes(StandardCharsets.UTF_8)))
                        .with(user("staff"))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(登録した件数()).isZero();
    }

    @Test
    void ひな形はBOMと見出しだけでそのまま行を足して読み込める() throws Exception {
        byte[] ひな形 = mockMvc.perform(get("/products/import/template"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", Matchers.containsString("attachment")))
                .andReturn().getResponse().getContentAsByteArray();

        assertThat(new String(ひな形, StandardCharsets.UTF_8)).isEqualTo("\uFEFF" + 見出し);
        読み込む(new String(ひな形, StandardCharsets.UTF_8) + 行("ハム"), StandardCharsets.UTF_8)
                .andExpect(redirectedUrl("/products/import?registered=1"));
    }

    @Test
    void 誤りの行はすべて一覧し既定ではどれも登録しない() throws Exception {
        String 中身 = 見出し + 行("ハム") + 行("高すぎ").replace(",1200,", ",千円,") + 行("惣菜").replace("加工品", "総菜");

        読み込む(中身, StandardCharsets.UTF_8)
                .andExpect(誤りの行(3, "価格は数字だけで書いてください（例：1200）"))
                .andExpect(誤りの行(4, "総菜では冷蔵を選べません"))
                .andExpect(content().string(Matchers.containsString("登録 0 件、誤り 2 件")));

        assertThat(登録した件数()).isZero();
    }

    @Test
    void 誤りの行以外を登録すると成功と失敗の件数を出す() throws Exception {
        String 中身 = 見出し + 行("ハム") + 行("惣菜").replace("加工品", "総菜") + 行("ベーコン");

        誤りの行以外を読み込む(中身)
                .andExpect(status().isOk())
                .andExpect(誤りの行(3, "総菜では冷蔵を選べません"))
                .andExpect(content().string(Matchers.containsString("登録 2 件、誤り 1 件")));

        assertThat(登録した件数()).isEqualTo(2);
    }

    @Test
    void 登録済みの商品名の行は誤りになり読み直しても二重に登録されない() throws Exception {
        読み込む(見出し + 行("ハム"), StandardCharsets.UTF_8);

        誤りの行以外を読み込む(見出し + 行("ハム") + 行("ベーコン"))
                .andExpect(誤りの行(2, "同じ商品名の商品が登録されています"))
                .andExpect(content().string(Matchers.containsString("登録 1 件、誤り 1 件")));

        assertThat(登録した件数()).isEqualTo(2);
    }

    @Test
    void ファイルの中で同じ商品名の2回目の行は誤りになる() throws Exception {
        誤りの行以外を読み込む(見出し + 行("ハム") + 行("ハム"))
                .andExpect(誤りの行(3, "2 行目と同じ商品名です"));

        assertThat(登録した件数()).isEqualTo(1);
    }

    @Test
    void 選べる値でない欄は書ける値を示す() throws Exception {
        String 中身 = 見出し + 行("ハム").replace("加工品", "肉") + 行("ベーコン").replace("外税", "")
                + 行("コロッケ").replace(",1200,", ",\"1,200\",");

        読み込む(中身, StandardCharsets.UTF_8)
                .andExpect(誤りの行(2, "商品区分は、食肉・加工品・総菜・半調理品のどれかにしてください"))
                .andExpect(誤りの行(3, "税区分は、外税・内税・非課税のどれかにしてください"))
                .andExpect(誤りの行(4, "価格は数字だけで書いてください（例：1200）"));
    }

    @Test
    void 誤りの一覧は商品名を示し何も登録していないことを伝える() throws Exception {
        読み込む(見出し + 行("惣菜").replace("加工品", "総菜"), StandardCharsets.UTF_8)
                .andExpect(content().string(Matchers.containsString("<td>惣菜" + 印 + "</td>")))
                .andExpect(content().string(Matchers.containsString("どの商品も登録していません")));
    }

    @Test
    void 誤りの行は商品名を押さえず後の正しい行は登録できる() throws Exception {
        誤りの行以外を読み込む(見出し + 行("ハム").replace("加工品", "ギフトセット") + 行("ハム"))
                .andExpect(content().string(Matchers.containsString("登録 1 件、誤り 1 件")));

        assertThat(登録した件数()).isEqualTo(1);
    }

    @Test
    void 価格は直営小売の単価として今日から適用する() throws Exception {
        読み込む(見出し + 行("ハム"), StandardCharsets.UTF_8);

        String 条件 = "SELECT CAST(u.\"販路\" AS VARCHAR) || ' ' || CAST(CAST(u.\"販売単価\" AS INTEGER) AS VARCHAR)"
                + " || ' ' || CAST(u.\"適用開始日\" AS VARCHAR) FROM \"販路別販売単価\" u"
                + " JOIN \"商品マスタ\" p ON p.\"商品コード\" = u.\"商品コード\" WHERE p.\"商品名\" = ?";

        assertThat(jdbc.queryForObject(条件, String.class, "ハム" + 印)).isEqualTo("直営小売 1200 " + LocalDate.now(時計));
    }

    @Test
    void 見出しの前後の空白は読み飛ばす() throws Exception {
        読み込む(見出し.replace(",原価", " , 原価 ") + 行("ハム"), StandardCharsets.UTF_8)
                .andExpect(redirectedUrl("/products/import?registered=1"));
    }

    @Test
    void 画面は価格の意味と区分ごとの組み合わせを示す() throws Exception {
        mockMvc.perform(get("/products/import"))
                .andExpect(content().string(Matchers.containsString("計量売りは 100 g あたり")))
                .andExpect(content().string(Matchers.containsString("外税は税抜、内税は税込")))
                .andExpect(content().string(
                        Matchers.matchesPattern("(?s).*<td>総菜</td>\\s*<td>個数売り</td>\\s*<td>常温</td>.*")));
    }

    @Test
    void 画面は登録の仕方を選べて既定は全件そろったときだけ() throws Exception {
        mockMvc.perform(get("/products/import"))
                .andExpect(content().string(Matchers.matchesPattern(
                        "(?s).*value=\"全部の行が正しいときだけ\"[^>]*checked.*value=\"誤りの行以外\".*")));
    }

    private static ResultMatcher 誤りの行(int 行番号, String 理由) {
        return content().string(Matchers.matchesPattern(
                "(?s).*<td>" + 行番号 + "</td>\\s*<td>[^<]*</td>\\s*<td>" + Pattern.quote(理由) + "</td>.*"));
    }

    private ResultActions 誤りの行以外を読み込む(String 中身) throws Exception {
        return mockMvc.perform(multipart("/products/import")
                .file(new MockMultipartFile("file", 中身.getBytes(StandardCharsets.UTF_8)))
                .param("mode", "誤りの行以外")
                .with(csrf()));
    }

    private String 行(String 名称) {
        return 名称 + 印 + ",よみ,加工品,個数売り,冷蔵,1200,外税,軽減税率,切り捨て,200g,500\r\n";
    }

    private int 登録した件数() {
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT count(*) FROM \"商品マスタ\" WHERE \"商品名\" LIKE ?", Integer.class, "%" + 印));
    }

    private ResultActions 読み込む(String 中身, Charset 文字コード) throws Exception {
        return 読み込む(中身.getBytes(文字コード));
    }

    private ResultActions 読み込む(byte[] 中身) throws Exception {
        return mockMvc.perform(multipart("/products/import")
                .file(new MockMultipartFile("file", 中身))
                .with(csrf()));
    }
}
