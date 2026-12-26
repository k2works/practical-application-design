package com.example.productionmanagement.production.application;

import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.担当者一覧;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.設備一覧;

/** 現場の画面に出す、製品、工程、設備、担当者。画面を 1 回作る間に、1 度だけ読む。 */
public record 現場の選択肢(製品一覧 製品, 工程一覧 工程, 設備一覧 設備, 担当者一覧 担当者) {
}
