package com.example.salesmanagement.ecorder.application;

/** 配送依頼の 1 行（H22：形は仮）。届け先は個人情報なので、ログ・監査に出さない。 */
public record 配送依頼の行(String 注文番号, String 配送方法, String 届け先氏名, String 電話番号, String 配送先, String 品目) {

    @Override
    public String toString() {
        return "配送依頼の行(" + 注文番号 + "。届け先は出さない)";
    }
}
