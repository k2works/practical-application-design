package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.proposal.domain.抽出された顧客;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 案内対象の抽出の結果。件数は、上限で切る前の全体の数。一覧は、上限までの顧客（顧客番号の順）。
 * 氏名は表示のためだけに持ち、保存せず、ログ・監査に書かない（IT7 Q11）。
 */
@ValueObject
public record 案内対象の抽出結果(int 件数, List<抽出された顧客> 顧客) {

    public 案内対象の抽出結果 {
        顧客 = List.copyOf(顧客);
    }

    /** 一覧に出しきれない顧客がいる。画面は、件数だけを示し、条件の絞り込みを案内する。 */
    public boolean 上限を超えた() {
        return 件数 > 顧客.size();
    }
}
