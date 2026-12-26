package com.example.salesmanagement.productplan.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.product.application.ギフトセットの登録;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.testsupport.ギフトセットの仕込み;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.time.LocalDateTime;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.salesmanagement.productplan.application.商品企画の照会;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/** S-20 商品企画、S-21 企画の詳細、試作の記録（US-27）。起こし、試作を記録し、採用か見送りかを決める。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 商品企画画面Test {

    private static final String 一覧 = "/product-plans";
    private static final String 試作 = "/prototypes";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品企画の照会 照会;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private 商品の登録 単品の登録;

    @Autowired
    private ギフトセットの登録 ギフトの登録;

    @Test
    void 一覧の画面は_企画を起こす入力を出す() throws Exception {
        mockMvc.perform(get(一覧))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("name=\"name\"")))
                .andExpect(content().string(Matchers.containsString("name=\"aim\"")))
                .andExpect(content().string(Matchers.containsString("name=\"channel\"")));
    }

    @Test
    void 企画を起こすと_詳細に移り_企画中で名称と狙いが出る_一覧にも出る() throws Exception {
        String 名称 = "画面の企画-" + UUID.randomUUID();

        String 詳細 = 起こす(名称);

        mockMvc.perform(get(詳細)).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(名称)))
                .andExpect(content().string(Matchers.containsString("企画中")))
                .andExpect(content().string(Matchers.containsString("在庫の冷凍肉を使い切る")));
        mockMvc.perform(get(一覧)).andExpect(content().string(Matchers.containsString(名称)));
    }

    @Test
    void 名称が空なら_メッセージで断り_入力を残す() throws Exception {
        mockMvc.perform(post(一覧).with(csrf()).param("name", " ").param("aim", "狙いの入力").param("channel", "店頭"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("名称がありません")))
                .andExpect(content().string(Matchers.containsString("value=\"店頭\"")));
    }

    @Test
    void 試作を記録すると_試作評価になり_メモと原価が詳細に出る() throws Exception {
        String 詳細 = 起こす("試作の企画-" + UUID.randomUUID());
        String 番号 = 詳細.substring(詳細.lastIndexOf('/') + 1);

        mockMvc.perform(post(試作 + "/" + 番号).with(csrf()).param("memo", "焼き色はよい").param("cost", "320"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("試作評価")))
                .andExpect(content().string(Matchers.containsString("焼き色はよい")))
                .andExpect(content().string(Matchers.containsString(">320<")));
    }

    @Test
    void 試作の原価が数字でなければ_メッセージで断る() throws Exception {
        String 番号 = 番号(起こす("原価の誤り-" + UUID.randomUUID()));

        mockMvc.perform(post(試作 + "/" + 番号).with(csrf()).param("memo", "メモ").param("cost", "abc"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("原価の見込みは、数字で入れてください")));
    }

    @Test
    void 試作のあと理由を付けて採用すると_採用と理由が出る_試作の前は断る() throws Exception {
        String 詳細 = 起こす("採用の企画-" + UUID.randomUUID());
        String 番号 = 番号(詳細);
        mockMvc.perform(post(詳細 + "/adopt").with(csrf()).param("reason", "理由"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("採用できるのは")));
        mockMvc.perform(post(試作 + "/" + 番号).with(csrf()).param("memo", "メモ").param("cost", "300"));

        mockMvc.perform(post(詳細 + "/adopt").with(csrf()).param("reason", "原価が収まる"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("採用")))
                .andExpect(content().string(Matchers.containsString("原価が収まる")));
    }

    @Test
    void 採用した企画を商品として登録すると_商品コードと商品登録済が出る() throws Exception {
        String 詳細 = 起こす("登録の企画-" + UUID.randomUUID());
        mockMvc.perform(post(試作 + "/" + 番号(詳細)).with(csrf()).param("memo", "メモ").param("cost", "300"));
        mockMvc.perform(post(詳細 + "/adopt").with(csrf()).param("reason", "原価が収まる"));
        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("商品として登録する")));

        mockMvc.perform(post(詳細 + "/product").with(csrf()).params(商品の入力("1000")))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("商品登録済")))
                .andExpect(content().string(Matchers.containsString("商品コード")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("商品として登録する"))));
    }

    @Test
    void 店舗評価の原価は_0_ではなく_ダッシュで出す() throws Exception {
        String 詳細 = 起こす("ダッシュの企画-" + UUID.randomUUID());
        mockMvc.perform(post(詳細 + "/store-evaluation").with(csrf()).param("memo", "評判がよい"));

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("評判がよい")))
                .andExpect(content().string(Matchers.containsString(">—</td>")));
    }

    @Test
    void 売れ始めると_販売中と販売開始日が出る() throws Exception {
        String 詳細 = 起こす("売れ始めの企画-" + UUID.randomUUID());
        mockMvc.perform(post(試作 + "/" + 番号(詳細)).with(csrf()).param("memo", "メモ").param("cost", "300"));
        mockMvc.perform(post(詳細 + "/adopt").with(csrf()).param("reason", "原価が収まる"));
        mockMvc.perform(post(詳細 + "/product").with(csrf()).params(商品の入力("1000")));
        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.not(Matchers.containsString("販売開始日"))));

        販売の仕込み.仕込む(jdbc, 照会.商品(番号(詳細)).orElseThrow().値(), LocalDateTime.of(2030, 4, 1, 9, 0));

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("販売中")))
                .andExpect(content().string(Matchers.containsString("販売開始日")))
                .andExpect(content().string(Matchers.containsString("2030-04-01")));
    }

    @Test
    void 商品の登録の誤りは_メッセージで返り_採用のまま() throws Exception {
        String 詳細 = 起こす("登録の誤り-" + UUID.randomUUID());
        mockMvc.perform(post(試作 + "/" + 番号(詳細)).with(csrf()).param("memo", "メモ").param("cost", "300"));
        mockMvc.perform(post(詳細 + "/adopt").with(csrf()).param("reason", "原価が収まる"));

        mockMvc.perform(post(詳細 + "/product").with(csrf()).params(商品の入力("abc")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("単価は 1 円以上の整数で入力してください")));

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("商品として登録する")));
    }

    private static MultiValueMap<String, String> 商品の入力(String 単価) {
        LinkedMultiValueMap<String, String> 入力 = new LinkedMultiValueMap<>();
        入力.add("category", "加工品");
        入力.add("saleUnit", "個数売り");
        入力.add("temperatureZone", "冷蔵");
        入力.add("taxType", "外税");
        入力.add("taxRateType", "軽減税率");
        入力.add("rounding", "切り捨て");
        入力.add("retailUnitPrice", 単価);
        return 入力;
    }

    @Test
    void 店舗の評価を残すと_種別つきで詳細に出る_試作評価になる() throws Exception {
        String 詳細 = 起こす("評価の企画-" + UUID.randomUUID());

        mockMvc.perform(post(詳細 + "/store-evaluation").with(csrf()).param("memo", "常連に評判がよい"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("店舗評価")))
                .andExpect(content().string(Matchers.containsString("常連に評判がよい")))
                .andExpect(content().string(Matchers.containsString("試作評価")));
    }

    @Test
    void 店舗の評価のメモが空なら_メッセージで断る() throws Exception {
        String 詳細 = 起こす("評価の誤り-" + UUID.randomUUID());

        mockMvc.perform(post(詳細 + "/store-evaluation").with(csrf()).param("memo", " "))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("メモがありません")));
    }

    @Test
    void 試作に写真を添えると_詳細に出て_画像として返る() throws Exception {
        String 詳細 = 起こす("写真の企画-" + UUID.randomUUID());
        String 番号 = 番号(詳細);
        byte[] 写真 = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 9, 8, 7};

        mockMvc.perform(multipart(試作 + "/" + 番号).file(new MockMultipartFile("photo", "a.jpg", "image/jpeg", 写真))
                        .with(csrf()).param("memo", "写真つき").param("cost", "310"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString(詳細 + "/photos/1")));
        byte[] 返り = mockMvc.perform(get(詳細 + "/photos/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/jpeg"))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(返り).containsExactly(写真);
    }

    @Test
    void 画像でない写真は_メッセージで断り_試作も記録しない() throws Exception {
        String 詳細 = 起こす("写真の誤り-" + UUID.randomUUID());
        String 番号 = 番号(詳細);

        mockMvc.perform(multipart(試作 + "/" + 番号)
                        .file(new MockMultipartFile("photo", "a.jpg", "image/jpeg", "文字".getBytes(UTF_8)))
                        .with(csrf()).param("memo", "誤り").param("cost", "310"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("JPEG か PNG")));

        mockMvc.perform(get(詳細)).andExpect(content().string(Matchers.containsString("試作はまだありません")));
    }

    @Test
    void 写真の無い試作は_写真を返さない() throws Exception {
        String 詳細 = 起こす("写真なし-" + UUID.randomUUID());
        mockMvc.perform(post(試作 + "/" + 番号(詳細)).with(csrf()).param("memo", "メモ").param("cost", "1"));

        mockMvc.perform(get(詳細 + "/photos/1")).andExpect(status().isNotFound());
    }

    @Test
    void 見送ると_理由が出る() throws Exception {
        String 詳細 = 起こす("見送りの企画-" + UUID.randomUUID());

        mockMvc.perform(post(詳細 + "/reject").with(csrf()).param("reason", "原料が足りない"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("見送り")))
                .andExpect(content().string(Matchers.containsString("原料が足りない")));
    }

    @Test
    void 試作の画面は_試作できる企画だけを出し_見送った企画は出さない() throws Exception {
        String 出る = "試作の対象-" + UUID.randomUUID();
        String 出ない = "見送り済み-" + UUID.randomUUID();
        起こす(出る);
        mockMvc.perform(post(起こす(出ない) + "/reject").with(csrf()).param("reason", "やめる"));

        String 本文 = mockMvc.perform(get(試作)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertThat(本文).contains(出る, "name=\"memo\"", "name=\"cost\"").doesNotContain(出ない);
    }

    @Test
    void 存在しない企画は_メッセージで断る() throws Exception {
        mockMvc.perform(get(一覧 + "/PLAN-NONE"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("がありません")));
    }

    @Test
    void 商品にする欄は_総菜と常温も選べ_総菜を商品にできる() throws Exception {
        String 詳細 = 採用する("総菜の企画-" + UUID.randomUUID(), "300");
        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("<option value=\"総菜\"")))
                .andExpect(content().string(Matchers.containsString("<option value=\"常温\"")));

        LinkedMultiValueMap<String, String> 入力 = new LinkedMultiValueMap<>(商品の入力("500"));
        入力.set("category", "総菜");
        入力.set("temperatureZone", "常温");
        mockMvc.perform(post(詳細 + "/product").with(csrf()).params(入力))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get(詳細)).andExpect(content().string(Matchers.containsString("商品登録済")));
    }

    @Test
    void 商品にする欄は_引き継ぐ原価を単位つきで出し_単価を入れると粗利の見込みが出る() throws Exception {
        String 詳細 = 採用する("粗利の企画-" + UUID.randomUUID(), "300");

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("引き継ぐ原価")))
                .andExpect(content().string(Matchers.containsString("300 円")))
                .andExpect(content().string(Matchers.containsString("個数売りは 1 個、計量売りは 100 g")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("粗利の見込み："))));

        mockMvc.perform(get(詳細).param("retailUnitPrice", "1000"))
                .andExpect(content().string(Matchers.containsString("粗利の見込み：700 円（70.0%）")))
                .andExpect(content().string(Matchers.containsString("value=\"1000\"")));
        mockMvc.perform(get(詳細).param("retailUnitPrice", "250"))
                .andExpect(content().string(Matchers.containsString("粗利の見込み：-50 円（-20.0%）")))
                .andExpect(content().string(Matchers.containsString("原価割れ")));
        mockMvc.perform(get(詳細).param("retailUnitPrice", "abc"))
                .andExpect(content().string(Matchers.containsString("単価は 1 円以上の整数で入力してください")));
    }

    @Test
    void 店舗の評価だけで採用した企画は_引き継ぐ原価がなく_粗利は出さない() throws Exception {
        String 詳細 = 起こす("原価なし-" + UUID.randomUUID());
        mockMvc.perform(post(詳細 + "/store-evaluation").with(csrf()).param("memo", "評判がよい"));
        mockMvc.perform(post(詳細 + "/adopt").with(csrf()).param("reason", "店舗が欲しがる"));

        mockMvc.perform(get(詳細).param("retailUnitPrice", "1000"))
                .andExpect(content().string(Matchers.containsString("引き継ぐ原価：なし")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("粗利の見込み："))));
    }

    @Test
    void 採用した企画の詳細は_ギフトセットの登録への導線と紐づけの入力を出す() throws Exception {
        String 名称 = "ギフトの導線-" + UUID.randomUUID();
        String 詳細 = 採用する(名称, "300");

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("href=\"/gift-sets/new?name=")))
                .andExpect(content().string(Matchers.containsString("name=\"productCode\"")))
                .andExpect(content().string(Matchers.containsString("ギフトセットを紐づける")));
    }

    @Test
    void 登録したギフトセットを紐づけると_商品登録済になり_商品コードが出る() throws Exception {
        // 画面の操作のあとは、テストのスレッドのログイン情報が消えるので、直接の登録は先に済ませる。
        String ギフト = ギフトセットの仕込み.仕込む(単品の登録, ギフトの登録).値();
        String 詳細 = 採用する("紐づけの企画-" + UUID.randomUUID(), "300");

        mockMvc.perform(post(詳細 + "/gift-set").with(csrf()).param("productCode", ギフト))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("商品登録済")))
                .andExpect(content().string(Matchers.containsString(ギフト)))
                .andExpect(content().string(Matchers.not(Matchers.containsString("ギフトセットを紐づける"))));
    }

    @Test
    void ギフトセットでない商品コードは_メッセージで断り_採用のまま() throws Exception {
        String 詳細 = 採用する("紐づけの誤り-" + UUID.randomUUID(), "300");

        mockMvc.perform(post(詳細 + "/gift-set").with(csrf()).param("productCode", "PD-NONE"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("ギフトセットではありません（商品コード PD-NONE）")));

        mockMvc.perform(get(詳細)).andExpect(content().string(Matchers.containsString("ギフトセットを紐づける")));
    }

    @Test
    void 採用したあとでも_商品にする前なら_見送れる() throws Exception {
        String 詳細 = 採用する("採用後に見送る-" + UUID.randomUUID(), "300");
        mockMvc.perform(get(詳細)).andExpect(content().string(Matchers.containsString("見送る")));

        mockMvc.perform(post(詳細 + "/reject").with(csrf()).param("reason", "原料が値上がりした"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString("見送り")))
                .andExpect(content().string(Matchers.containsString("原料が値上がりした")));
    }

    @Test
    void 商品にした企画の詳細には_見送りの入力を出さない() throws Exception {
        String 詳細 = 採用する("商品にした企画-" + UUID.randomUUID(), "300");
        mockMvc.perform(post(詳細 + "/product").with(csrf()).params(商品の入力("1000")));

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.not(Matchers.containsString("<legend>見送る</legend>"))));
        mockMvc.perform(post(詳細 + "/reject").with(csrf()).param("reason", "やはり"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("見送れるのは、商品にする前")));
    }

    @Test
    void 企画を起こす画面は_名称と狙いをURLで受けない_改良の元の企画番号だけを受ける() throws Exception {
        mockMvc.perform(get(一覧).param("name", "漏れる名称").param("aim", "漏れる狙い"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("漏れる名称"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("漏れる狙い"))));
        mockMvc.perform(get(一覧).param("improve", "PLAN-0"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("（改良）"))));
    }

    private String 採用する(String 名称, String 原価) throws Exception {
        String 詳細 = 起こす(名称);
        mockMvc.perform(post(試作 + "/" + 番号(詳細)).with(csrf()).param("memo", "メモ").param("cost", 原価));
        mockMvc.perform(post(詳細 + "/adopt").with(csrf()).param("reason", "原価が収まる"));
        return 詳細;
    }

    private String 起こす(String 名称) throws Exception {
        return mockMvc.perform(post(一覧).with(csrf()).param("name", 名称)
                        .param("aim", "在庫の冷凍肉を使い切る").param("channel", "店頭"))
                .andExpect(redirectedUrlPattern("/product-plans/PLAN*"))
                .andReturn().getResponse().getRedirectedUrl();
    }

    private static String 番号(String 詳細のパス) {
        return 詳細のパス.substring(詳細のパス.lastIndexOf('/') + 1);
    }
}
