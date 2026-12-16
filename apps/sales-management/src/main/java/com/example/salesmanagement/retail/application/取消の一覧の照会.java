package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.取消の規則;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.retail.domain.販売の一覧;
import com.example.salesmanagement.shared.前日以前の取消の権限;
import java.time.Clock;
import com.example.salesmanagement.retail.domain.販売の明細の一覧;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 取消の画面に出す、ある日の販売の一覧。前日以前の日は、取り消せる利用者にだけ見せる。 */
@Service
@Transactional(readOnly = true)
public class 取消の一覧の照会 {

    private final 店頭販売リポジトリ 販売一覧;
    private final 前日以前の取消の権限 権限;
    private final Clock 時計;

    public 取消の一覧の照会(店頭販売リポジトリ 販売一覧, 前日以前の取消の権限 権限, Clock 時計) {
        this.販売一覧 = 販売一覧;
        this.権限 = 権限;
        this.時計 = 時計;
    }

    public LocalDate 今日() {
        return LocalDate.now(時計);
    }

    /** 日付を選べるか。前日以前を取り消せる利用者だけ。 */
    public boolean 日付を選べる() {
        return 権限.持つ();
    }

    /** 取り消す前に確かめる明細。一覧と同じ日付の規則を通した後にだけ返す。 */
    public 販売の明細の一覧 明細(LocalDate 日, String 番号) {
        new 取消の規則(今日(), 権限.持つ()).確かめる(日);
        return 販売一覧.明細(番号);
    }

    public 販売の一覧 一覧(LocalDate 日) {
        new 取消の規則(今日(), 権限.持つ()).確かめる(日);
        return 販売一覧.その日の販売(日);
    }
}
