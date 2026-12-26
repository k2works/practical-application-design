package com.example.productionmanagement.shipping.application;

import com.example.productionmanagement.shipping.domain.納品数量;
import java.util.List;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shipping.domain.出荷;
import com.example.productionmanagement.shipping.domain.出荷リポジトリ;
import com.example.productionmanagement.shipping.domain.出荷番号;
import com.example.productionmanagement.shipping.domain.納品;
import com.example.productionmanagement.shipping.domain.納品実績;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 指示した出荷の、納品実績を登録する。ここで初めて製品在庫が減る。 */
@Service
public class 納品の登録 {

    private final 受注明細の確保 確保;
    private final 出荷リポジトリ 出荷の保管庫;
    private final 納品の記録 記録;
    private final Clock 時計;

    public 納品の登録(受注明細の確保 確保, 出荷リポジトリ 出荷の保管庫, 納品の記録 記録, Clock 時計) {
        this.確保 = 確保;
        this.出荷の保管庫 = 出荷の保管庫;
        this.記録 = 記録;
        this.時計 = 時計;
    }

    /** 受注明細、出荷、在庫の順に押さえる。送り直しは、ほかの判定より先に見分ける。 */
    @Transactional
    public 納品 登録する(出荷番号 番号, 納品実績 実績) {
        出荷 対象 = 出荷の保管庫.読む(番号).orElseThrow(() -> new 業務ルール違反("出荷を選び直してください"));
        List<受注明細> 明細 = 確保.押さえる(対象.受注明細().値());
        Optional<納品> 一度目 = 出荷の保管庫.要求の納品(実績.要求());
        if (一度目.isPresent()) {
            return 一度目.filter(new 納品(番号, 対象.そろえる(実績))::equals).orElseThrow(登録済み::違う内容);
        }
        LocalDateTime 今 = LocalDateTime.now(時計);
        出荷 出荷 = 出荷の保管庫.押さえて読む(番号).orElseThrow();
        納品 納品 = 出荷.納品する(実績, 今.toLocalDate());
        記録.残す(出荷, 納品, 今);
        確保.保存する(明細.stream()
                .map(一つ -> 一つ.納品を反映する(数(納品, 一つ)))
                .toList());
        return 納品;
    }

    private static int 数(納品 納品, 受注明細 明細) {
        return 納品.実績().数量().値().stream()
                .filter(数量 -> 数量.受注明細().equals(明細.番号()))
                .mapToInt(納品数量::数)
                .sum();
    }
}
