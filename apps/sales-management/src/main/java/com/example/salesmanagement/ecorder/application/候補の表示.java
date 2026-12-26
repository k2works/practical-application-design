package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.shared.顧客の表示;
import java.time.LocalDate;
import java.util.Optional;

/** 画面に出す統合の候補。どの手がかりで一致したかと、同姓同名を見分ける最終来店日を添える。 */
public record 候補の表示(顧客の表示 顧客, boolean 電話の一致, boolean メールの一致, Optional<LocalDate> 最終来店日) {
}
