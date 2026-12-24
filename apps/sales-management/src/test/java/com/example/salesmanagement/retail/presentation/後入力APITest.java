package com.example.salesmanagement.retail.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 紙の控えの販売を、あとから過去の日時と紙の金額で入力する（US-47）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 後入力APITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private Clock 時計;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    @WithMockUser("staff")
    void 紙の金額で記録し_後入力の印が付き_売上は指定した販売日に紙の金額で計上される() throws Exception {
        String 控え = "R-" + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime 日時 = LocalDateTime.now(時計).minusDays(1).withHour(15).withMinute(30);

        String 番号 = 入力する(new 控えの入力(UUID.randomUUID(), 日時, 控え, 商品を登録する(), 2, 2000, null, false))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalIncludingTax").value(2000))
                .andExpect(jsonPath("$.subtotal").value(1852))
                .andExpect(jsonPath("$.tax").value(148))
                .andReturn().getResponse().getContentAsString().replaceAll(".*\"saleNumber\":\"([^\"]+)\".*", "$1");

        assertThat(jdbc.queryForObject("SELECT \"後入力\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?",
                Boolean.class, 番号)).isTrue();
        assertThat(jdbc.queryForObject("SELECT \"外部伝票番号\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?",
                String.class, 番号)).isEqualTo(控え);
        assertThat(jdbc.queryForObject("SELECT CAST(\"販売日\" AS VARCHAR) FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?",
                String.class, 番号)).isEqualTo(日時.toLocalDate().toString());
        assertThat(jdbc.queryForObject("SELECT CAST(u.\"売上合計\" AS BIGINT) FROM \"売上データ\" u"
                + " JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\" WHERE s.\"店頭販売番号\" = ?",
                Long.class, 番号)).isEqualTo(2000L);
        assertThat(jdbc.queryForObject("SELECT CAST(u.\"売上日\" AS VARCHAR) FROM \"売上データ\" u"
                + " JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\" WHERE s.\"店頭販売番号\" = ?",
                String.class, 番号)).isEqualTo(日時.toLocalDate().toString());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"監査ログデータ\" WHERE \"レコードID\" = ?",
                Integer.class, 番号)).isPositive();
    }

    @Test
    @WithMockUser("staff")
    void 同じ控え番号は二重に入力できない() throws Exception {
        String 控え = "R-" + UUID.randomUUID().toString().substring(0, 8);
        String 商品 = 商品を登録する();
        LocalDateTime 日時 = LocalDateTime.now(時計).minusHours(2);
        入力する(new 控えの入力(UUID.randomUUID(), 日時, 控え, 商品, 1, 1000, null, false)).andExpect(status().isCreated());

        入力する(new 控えの入力(UUID.randomUUID(), 日時.minusHours(1), 控え, 商品, 1, 1000, null, false))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("この控え番号はすでに入力されています"));
    }

    @Test
    @WithMockUser("staff")
    void 控え番号のない控えは_日時と合計が同じなら確認がなければ断り_確認すれば入力できる() throws Exception {
        String 商品 = 商品を登録する();
        LocalDateTime 日時 = LocalDateTime.now(時計).minusHours(5).withSecond(0).withNano(0);
        入力する(new 控えの入力(UUID.randomUUID(), 日時, null, 商品, 1, 1080, null, false)).andExpect(status().isCreated());

        入力する(new 控えの入力(UUID.randomUUID(), 日時, null, 商品, 1, 1080, null, false))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value(
                        "日時と合計が同じ後入力の販売がすでにあります。重複でなければ「それでも入力する」を選んでください"));
        入力する(new 控えの入力(UUID.randomUUID(), 日時, null, 商品, 1, 1080, null, true)).andExpect(status().isCreated());
    }

    @Test
    @WithMockUser("staff")
    void 控え番号のない控えは_商品が違っても日時と合計が同じなら確認を求める() throws Exception {
        LocalDateTime 日時 = LocalDateTime.now(時計).minusHours(6).withSecond(0).withNano(0);
        String 一つ目 = 商品を登録する();
        String 二つ目 = 商品を登録する();
        入力する(new 控えの入力(UUID.randomUUID(), 日時, null, 一つ目, 1, 2160, null, false))
                .andExpect(status().isCreated());

        入力する(new 控えの入力(UUID.randomUUID(), 日時, null, 二つ目, 1, 2160, null, false))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    @WithMockUser("staff")
    void 控えの合計が明細の合計と違えば断る() throws Exception {
        入力する(new 控えの入力(UUID.randomUUID(), LocalDateTime.now(時計).minusHours(1), null, 商品を登録する(), 1, 1000, 1200L, false))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("控えの合計（1200 円）と明細の合計（1000 円）が一致しません"));
    }

    @Test
    @WithMockUser("staff")
    void 同じ確定要求IDの再送は_記録済みの販売を返し二重に記録しない() throws Exception {
        UUID 要求 = UUID.randomUUID();
        String 控え = "R-" + UUID.randomUUID().toString().substring(0, 8);
        String 商品 = 商品を登録する();
        LocalDateTime 日時 = LocalDateTime.now(時計).minusHours(4);
        入力する(new 控えの入力(要求, 日時, 控え, 商品, 1, 500, null, false)).andExpect(status().isCreated());

        入力する(new 控えの入力(要求, 日時, 控え, 商品, 1, 500, null, false)).andExpect(status().isCreated());

        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"店頭販売データ\" WHERE \"外部伝票番号\" = ?",
                Integer.class, 控え)).isEqualTo(1);
    }

    @Test
    @WithMockUser("staff")
    void 未来の日時は断る() throws Exception {
        入力する(new 控えの入力(UUID.randomUUID(), LocalDateTime.now(時計).plusHours(1), null, 商品を登録する(), 1, 1000, null, false))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    @WithMockUser("staff")
    void 七日より前は店舗スタッフに断り_専務は入力できる() throws Exception {
        String 商品 = 商品を登録する();
        LocalDateTime 日時 = LocalDateTime.now(時計).minusDays(8);

        入力する(new 控えの入力(UUID.randomUUID(), 日時, null, 商品, 1, 1000, null, false)).andExpect(status().isForbidden());
        専務として入力する(UUID.randomUUID(), 日時, 商品).andExpect(status().isCreated());
    }

    private ResultActions 専務として入力する(UUID 要求, LocalDateTime 日時, String 商品) throws Exception {
        return mockMvc.perform(post("/api/v1/retail-sales/backfill")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                        .user("senmu"))
                .with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(本文(new 控えの入力(要求, 日時, null, 商品, 1, 1000, null, false))));
    }

    private ResultActions 入力する(控えの入力 入力) throws Exception {
        return mockMvc.perform(post("/api/v1/retail-sales/backfill").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(本文(入力)));
    }

    /** 控えに書かれた内容。 */
    private record 控えの入力(UUID 要求, LocalDateTime 日時, String 控え, String 商品, int 個数, long 紙の金額,
            Long 控えの合計, boolean 重複を承知) {
    }

    private static String 本文(控えの入力 入力) {
        UUID 要求 = 入力.要求();
        LocalDateTime 日時 = 入力.日時();
        String 控え = 入力.控え();
        String 商品 = 入力.商品();
        int 個数 = 入力.個数();
        long 紙の金額 = 入力.紙の金額();
        Long 控えの合計 = 入力.控えの合計();
        boolean 重複を承知 = 入力.重複を承知();
        return "{\"requestId\":\"" + 要求 + "\",\"saleDateTime\":\"" + 日時 + "\""
                + (控え == null ? "" : ",\"receiptNumber\":\"" + 控え + "\"")
                + (控えの合計 == null ? "" : ",\"paperTotal\":" + 控えの合計)
                + ",\"acknowledgeDuplicate\":" + 重複を承知
                + ",\"lines\":[{\"productCode\":\"" + 商品 + "\",\"quantity\":" + 個数
                + ",\"paperAmount\":" + 紙の金額 + "}]}";
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("後入力の商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
