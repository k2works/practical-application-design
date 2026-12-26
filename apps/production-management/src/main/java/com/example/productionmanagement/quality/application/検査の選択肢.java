package com.example.productionmanagement.quality.application;

import com.example.productionmanagement.master.domain.担当者;
import com.example.productionmanagement.master.domain.担当者一覧;
import com.example.productionmanagement.master.domain.製品一覧;

/** 検査の画面に出す、製品と担当者。画面を 1 回作る間に、1 度だけ読む。 */
public record 検査の選択肢(製品一覧 製品, 担当者一覧 担当者) {
}
