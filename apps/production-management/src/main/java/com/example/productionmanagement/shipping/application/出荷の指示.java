package com.example.productionmanagement.shipping.application;

import com.example.productionmanagement.sales.domain.受注リポジトリ;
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

    private final 受注リポジトリ 受注の保管庫;
    private final 出荷リポジトリ 出荷の保管庫;
    private final 出荷の作成 作成;
    private final Clock 時計;

    public 出荷の指示(受注リポジトリ 受注の保管庫, 出荷リポジトリ 出荷の保管庫, 出荷の作成 作成, Clock 時計) {
        this.受注の保管庫 = 受注の保管庫;
        this.出荷の保管庫 = 出荷の保管庫;
        this.作成 = 作成;
        this.時計 = 時計;
    }

    /** 受注明細を押さえてから、送り直しをほかの判定より先に見分ける。 */
    @Transactional
    public 出荷 指示する(受注明細番号 番号, 指示の内容 内容) {
        受注明細 明細 = 受注の保管庫.押さえて読む(番号).orElseThrow(出荷の指示::選び直し);
        Optional<出荷> 一度目 = 出荷の保管庫.指示の出荷(内容.要求());
        if (一度目.isPresent()) {
            return 一度目.filter(出荷 -> 出荷.同じ指示である(番号, 内容)).orElseThrow(登録済み::違う内容);
        }
        受注明細 指示後 = 明細.出荷指示済にする();
        出荷 出荷 = 作成.作る(出荷の保管庫.出荷待ちを読む(番号).orElseThrow(出荷の指示::選び直し), 内容, LocalDate.now(時計));
        受注の保管庫.状態を保存する(指示後);
        return 出荷;
    }

    private static 業務ルール違反 選び直し() {
        return new 業務ルール違反("受注明細を選び直してください");
    }
}
