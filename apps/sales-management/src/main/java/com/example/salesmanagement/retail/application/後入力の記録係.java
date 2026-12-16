package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.下書きの評価;
import com.example.salesmanagement.retail.domain.店頭販売;
import com.example.salesmanagement.retail.domain.後入力の内容;
import com.example.salesmanagement.retail.domain.後入力の行;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.retail.domain.販売の組み立て;
import com.example.salesmanagement.retail.domain.販売明細;
import com.example.salesmanagement.retail.domain.販売明細の集まり;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * 紙の控えから販売を組み立てて記録する。商品はいま売っているものから探し、税率は販売した日のもの、金額は紙の金額を使う。
 * 呼ぶ側のトランザクションで、販売・売上・監査を一緒に記録する。
 */
@Component
public class 後入力の記録係 {

    private final 販売の組み立て 組み立て;
    private final 記録先 記録先;
    private final 販売の番号と人 番号と人;
    private final 監査の記録 監査;

    public 後入力の記録係(販売の組み立て 組み立て, 記録先 記録先, 販売の番号と人 番号と人, 監査の記録 監査) {
        this.組み立て = 組み立て;
        this.記録先 = 記録先;
        this.番号と人 = 番号と人;
        this.監査 = 監査;
    }

    public LocalDateTime 今() {
        return 番号と人.今();
    }

    public 店頭販売 組み立てる(後入力の内容 内容, LocalDate 今日) {
        下書きの評価 評価 = 組み立て.評価する(内容.明細().下書き(), 今日, 内容.販売日時().toLocalDate());
        if (!評価.確定できる()) {
            throw new 業務ルール違反(評価.理由().最初の理由());
        }
        List<販売明細> 紙の明細 = new ArrayList<>();
        List<後入力の行> 控えの行 = 内容.明細().行();
        for (int 位置 = 0; 位置 < 控えの行.size(); 位置++) {
            紙の明細.add(評価.明細().明細().get(位置).紙の金額にする(控えの行.get(位置).紙の税込金額()));
        }
        return new 店頭販売(
                番号と人.番号(内容.販売日時().toLocalDate()),
                番号と人.後入力の記録(内容.確定要求ID(), 内容.販売日時(), 内容.控え番号()),
                new 販売明細の集まり(紙の明細),
                内容.付帯());
    }

    public 記録した販売 記録する(店頭販売 販売, 後入力の内容 内容) {
        記録先.記録する(販売);
        監査.記録する(監査操作.登録, new 記録の対象("店頭販売データ", 販売.番号().値()), "後入力（紙の控え）");
        return new 記録した販売(販売.番号(), 内容.明細().下書き(), 内容.付帯(), 販売.明細().金額());
    }
}
