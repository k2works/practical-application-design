package com.example.salesmanagement.product.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;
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
                String.class, "商品名: ハム" + 印 + "%"))
                .containsExactly("商品名: ハム" + 印 + "、店頭の単価: 1200 円");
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
                .andExpect(content().string(Matchers.containsString("3 行目: 総菜では冷蔵を選べません")));

        assertThat(登録した件数()).isZero();
    }

    @Test
    void ギフトセットの行は登録できない() throws Exception {
        読み込む(見出し + 行("ハム") + 行("詰合せ").replace("加工品", "ギフトセット"), StandardCharsets.UTF_8)
                .andExpect(content().string(Matchers.containsString("3 行目: ギフトセットは単品として登録できません")));

        assertThat(登録した件数()).isZero();
    }

    @Test
    void 列の数が違う行は理由を出す() throws Exception {
        読み込む(見出し + "ハム,はむ\r\n", StandardCharsets.UTF_8)
                .andExpect(content().string(Matchers.containsString("2 行目: 列の数が 11 ではありません")));
    }

    @Test
    void 見出しの行が違うファイルは読まない() throws Exception {
        読み込む("名前,値段\r\nハム,100\r\n", StandardCharsets.UTF_8)
                .andExpect(content().string(Matchers.containsString("1 行目の見出しが決まった形ではありません")));
    }

    @Test
    void 閉じていない引用符は理由を出す() throws Exception {
        読み込む(見出し + "\"ハム" + 印 + ",はむ\r\n", StandardCharsets.UTF_8)
                .andExpect(content().string(Matchers.containsString("引用符が閉じていません")));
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
