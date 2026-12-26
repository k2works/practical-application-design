package com.example.productionmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 監査ログに残す操作の対象。表の名前と、その表の行を指す業務番号。 */
@ValueObject
public record 監査の対象(String テーブル名, String レコードID) {
}
