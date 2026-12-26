package com.example.productionmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.かつ;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

public class 実績Steps {

    private static final String 担当者 = "WK-DEMO";

    @Autowired
    private 画面の操作 画面;

    @Autowired
    private 計画Steps 計画;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private HttpResponse<String> 応答;

    private Map<String, String> 送った内容;

    /** 担当者の登録の画面は Bolt 3 で作る。それまでは、DB に直接用意する。 */
    @かつ("プレス加工、組付、仕上の実績を順に {int} 個で登録する")
    public void 三つの工程の実績を登録する(int 数) throws IOException, InterruptedException {
        for (int 工順 = 1; 工順 <= 3; 工順++) {
            実績を登録する(工順, 数);
            assertThat(応答.body()).contains("を、" + 数 + " 個で完了しました");
        }
    }

    @もし("プレス加工の前に、組付の実績を {int} 個で登録する")
    public void 組付の実績を先に登録する(int 数) throws IOException, InterruptedException {
        担当者を用意する();
        String 組付の画面 = 実績の画面(2);
        // 入力欄が出ないので、別の画面のトークンで送る。
        応答 = 画面.送信する(実績の画面(1), 組付の画面, 入力(2, 数));
    }

    @かつ("プレス加工の実績を {int} 個で登録したが、応答が端末に届かなかった")
    public void 応答が届かなかった(int 数) throws IOException, InterruptedException {
        実績を登録する(1, 数);
    }

    @もし("同じ内容をもう一度送る")
    public void もう一度送る() throws IOException, InterruptedException {
        応答 = 画面.送信する(実績の画面(1), 実績の画面(1), 送った内容);
        assertThat(応答.statusCode()).isEqualTo(200);
        assertThat(応答.body()).contains("個で完了しました");
    }

    @ならば("プレス加工の実績は {int} 件だけ記録されている")
    public void 実績の件数を確かめる(int 件数) {
        assertThat(jdbcTemplate.queryForObject("""
                SELECT count(*) FROM "工程実績データ" WHERE "作業指示番号" = ? AND "工順" = 1""", Integer.class,
                計画.作ったロット())).isEqualTo(件数);
    }

    @ならば("{string} と断られる")
    public void 断られる(String 理由) {
        assertThat(応答.statusCode()).isEqualTo(422);
        assertThat(応答.body()).contains(理由);
    }

    @ならば("ロットは「{}」になる")
    public void ロットの状態が変わる(String 状態) throws IOException, InterruptedException {
        assertThat(画面.開く("/production-plans/" + 計画.計画した週の月曜()).body())
                .containsPattern("(?s)aria-label=\"" + 計画.作ったロット() + "\">.*?、" + 状態 + "</p>");
    }

    private void 実績を登録する(int 工順, int 数) throws IOException, InterruptedException {
        担当者を用意する();
        送った内容 = 入力(工順, 数);
        応答 = 画面.送信する(実績の画面(工順), 実績の画面(工順), 送った内容);
    }

    private static Map<String, String> 入力(int 工順, int 数) {
        return Map.of("request", UUID.randomUUID().toString(), "quantity", String.valueOf(数), "worker", 担当者,
                "setup", 工順 == 1 ? "30" : "");
    }

    private String 実績の画面(int 工順) {
        return "/production-lots/" + 計画.作ったロット() + "/results/" + 工順;
    }

    private void 担当者を用意する() {
        jdbcTemplate.update("""
                INSERT INTO "担当者マスタ" ("担当者コード", "担当者名", "部門コード", "作成者", "更新者")
                VALUES (?, '（架空）担当者', '200', 'test', 'test') ON CONFLICT DO NOTHING""", 担当者);
    }
}
