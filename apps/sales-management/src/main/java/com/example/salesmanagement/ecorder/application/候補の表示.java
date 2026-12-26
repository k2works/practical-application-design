package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.shared.顧客の表示;

/** 画面に出す統合の候補。どの手がかりで一致したかを添える。 */
public record 候補の表示(顧客の表示 顧客, boolean 電話の一致, boolean メールの一致) {
}
