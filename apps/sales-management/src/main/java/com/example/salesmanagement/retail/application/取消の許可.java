package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.取消の対象;
import com.example.salesmanagement.retail.domain.取消の規則;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.shared.前日以前の取消の権限;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

/**
 * 取り消してよいかを、取り消す前に確かめる。見つからない、取消済み、前日以前で権限がない、のどれかなら断る。
 */
@Component
public class 取消の許可 {

    private final 店頭販売リポジトリ 販売一覧;
    private final 前日以前の取消の権限 権限;
    private final Clock 時計;

    public 取消の許可(店頭販売リポジトリ 販売一覧, 前日以前の取消の権限 権限, Clock 時計) {
        this.販売一覧 = 販売一覧;
        this.権限 = 権限;
        this.時計 = 時計;
    }

    public 取消の対象 確かめる(String 販売番号) {
        取消の対象 対象 = 販売一覧.取消の対象を探す(販売番号)
                .orElseThrow(() -> new 業務ルール違反("販売が見つかりません"));
        if (対象.取消済み()) {
            throw new 業務ルール違反("この販売はすでに取り消されています");
        }
        new 取消の規則(LocalDate.now(時計), 権限.持つ()).確かめる(対象.販売日());
        return 対象;
    }
}
