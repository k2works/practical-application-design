package com.example.productionmanagement.shipping.domain;

import java.util.List;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 納品先へ送る、ひとまとまりの出荷。 */
@AggregateRoot
public record 出荷(
        @Identity 出荷番号 番号, 出荷する受注明細 受注明細, LocalDate 出荷予定日, 確定要求ID 要求, 出荷明細一覧 明細, 出荷状態 状態) {

    /** 応答が届かずに送り直された指示かどうか。要求の番号で見つけた出荷と比べる。 */
    public boolean 同じ指示である(List<受注明細番号> 相手, 指示の内容 内容) {
        return 受注明細.同じ組である(相手) && 出荷予定日.equals(内容.出荷予定日());
    }

    /** 納品は済んだことの記録なので、未来の日は受け付けない。 */
    public 納品 納品する(納品実績 実績, LocalDate 今日) {
        if (状態 == 出荷状態.取消) {
            throw new 業務ルール違反("取り消した出荷は、納品を登録できません");
        }
        if (状態 == 出荷状態.納品済) {
            throw new 登録済み("この出荷は、すでに納品実績を登録しています");
        }
        if (実績.出荷日().isAfter(今日) || 実績.納品日().isAfter(今日)) {
            throw new 業務ルール違反("出荷日と納品日には、今日までの日付を入力してください");
        }
        if (実績.納品日().isBefore(実績.出荷日())) {
            throw new 業務ルール違反("納品日には、出荷日以後の日付を入力してください");
        }
        return new 納品(番号, 実績);
    }

    /** 納品する前の出荷指示だけを、取り消せる。 */
    public 出荷 取り消す() {
        if (状態 == 出荷状態.取消) {
            throw new 登録済み("この出荷は、すでに取り消しています");
        }
        if (状態 == 出荷状態.納品済) {
            throw new 業務ルール違反("納品した出荷は、取り消せません");
        }
        return new 出荷(番号, 受注明細, 出荷予定日, 要求, 明細, 出荷状態.取消);
    }
}
