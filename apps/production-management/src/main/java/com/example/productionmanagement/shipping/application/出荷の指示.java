package com.example.productionmanagement.shipping.application;

import com.example.productionmanagement.shipping.domain.出荷待ち一覧;
import java.util.List;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shipping.domain.出荷;
import com.example.productionmanagement.shipping.domain.出荷リポジトリ;
import com.example.productionmanagement.shipping.domain.指示の内容;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 引当済の受注明細に、出荷を指示する。在庫は、納品実績を登録するまで減らさない。 */
@Service
public class 出荷の指示 {

    private final 受注明細の確保 確保;
    private final 出荷リポジトリ 出荷の保管庫;
    private final 出荷の作成 作成;
    private final Clock 時計;

    public 出荷の指示(受注明細の確保 確保, 出荷リポジトリ 出荷の保管庫, 出荷の作成 作成, Clock 時計) {
        this.確保 = 確保;
        this.出荷の保管庫 = 出荷の保管庫;
        this.作成 = 作成;
        this.時計 = 時計;
    }

    /** 受注明細を押さえてから、送り直しをほかの判定より先に見分ける。 */
    @Transactional
    public 出荷 指示する(List<受注明細番号> 番号, 指示の内容 内容) {
        List<受注明細> 明細 = 確保.押さえる(番号);
        Optional<出荷> 一度目 = 出荷の保管庫.指示の出荷(内容.要求());
        if (一度目.isPresent()) {
            return 一度目.filter(出荷 -> 出荷.同じ指示である(番号, 内容)).orElseThrow(登録済み::違う内容);
        }
        List<受注明細> 指示後 = 明細.stream().map(受注明細::出荷指示済にする).toList();
        出荷 出荷 = 作成.作る(出荷待ちを集める(番号), 内容, LocalDate.now(時計));
        確保.保存する(指示後);
        return 出荷;
    }

    private 出荷待ち一覧 出荷待ちを集める(List<受注明細番号> 番号) {
        return new 出荷待ち一覧(番号.stream()
                .map(一つ -> 出荷の保管庫.出荷待ちを読む(一つ)
                        .orElseThrow(() -> new 業務ルール違反("受注明細を選び直してください")))
                .toList());
    }
}
