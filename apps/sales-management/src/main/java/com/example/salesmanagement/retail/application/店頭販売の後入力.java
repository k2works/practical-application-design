package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.retail.domain.店頭販売;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.retail.domain.後入力の内容;
import com.example.salesmanagement.retail.domain.後入力の規則;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.shared.七日より前の後入力の権限;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客の存在の照会;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 紙の控えの販売を、あとから入力して記録する（US-47）。金額は紙の金額を正とし、売上は指定した販売日に計上する。
 * 同じ確定要求 ID の再送は、記録済みの販売を返す。
 */
@Service
public class 店頭販売の後入力 {

    private static final String 控えの重複 = "この控え番号はすでに入力されています";
    private static final String 同時の重複 = "同じ控えが同時に入力されました。入力済みかどうかを確かめてください";
    private static final String 日時と合計の重複 =
            "日時と合計が同じ後入力の販売がすでにあります。重複でなければ「それでも入力する」を選んでください";

    private final 店頭販売リポジトリ 販売一覧;
    private final 後入力の記録係 記録係;
    private final 顧客の存在の照会 顧客の存在;
    private final 七日より前の後入力の権限 権限;

    public 店頭販売の後入力(
            店頭販売リポジトリ 販売一覧, 後入力の記録係 記録係, 顧客の存在の照会 顧客の存在, 七日より前の後入力の権限 権限) {
        this.販売一覧 = 販売一覧;
        this.記録係 = 記録係;
        this.顧客の存在 = 顧客の存在;
        this.権限 = 権限;
    }

    @Transactional
    public 記録した販売 後入力する(後入力の内容 内容) {
        Optional<記録した販売> 記録済み = 販売一覧.探す(内容.確定要求ID());
        if (記録済み.isPresent()) {
            return 記録済み.get().再送に応える(内容.明細().下書き(), 内容.付帯());
        }
        LocalDateTime 今 = 記録係.今();
        new 後入力の規則(今, 権限.持つ()).確かめる(内容.販売日時());
        内容.控えの合計を照合する();
        顧客を確かめる(内容.付帯());
        店頭販売 販売 = 記録係.組み立てる(内容, 今.toLocalDate());
        重複を確かめる(内容, 販売);
        try {
            return 記録係.記録する(販売, 内容);
        } catch (DuplicateKeyException 重複) {
            // 同じ控えや同じ要求が同時に届き、相手が先に記録した。この記録は取り消される。
            throw new 業務ルール違反(同時の重複, 重複);
        }
    }

    private void 重複を確かめる(後入力の内容 内容, 店頭販売 販売) {
        if (内容.控え().isPresent() && 販売一覧.控え番号がある(内容.控え番号())) {
            throw new 業務ルール違反(控えの重複);
        }
        if (内容.控え().isEmpty() && !内容.重複を承知()
                && 販売一覧.同じ日時と合計の後入力がある(内容.販売日時(), 販売.明細().金額().税込().円())) {
            throw new 業務ルール違反(日時と合計の重複);
        }
    }

    private void 顧客を確かめる(会計の付帯 付帯) {
        if (付帯.顧客().filter(顧客 -> !顧客の存在.存在する(顧客)).isPresent()) {
            throw new 業務ルール違反("顧客が見つかりません");
        }
    }
}
