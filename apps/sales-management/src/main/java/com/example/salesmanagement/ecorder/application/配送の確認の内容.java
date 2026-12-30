package com.example.salesmanagement.ecorder.application;

/** 出荷を記録する前の、配送番号の見比べに添える、届け先の氏名と品目。電話・住所は持たない。画面に出すだけで、監査・ログには入れない。 */
public record 配送の確認の内容(String 届け先氏名, String 品目) {
}
