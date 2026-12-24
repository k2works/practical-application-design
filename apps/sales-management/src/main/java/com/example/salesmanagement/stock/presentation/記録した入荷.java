package com.example.salesmanagement.stock.presentation;

/**
 * 記録した入荷を、次の画面で知らせるための表示用の値。ロットが無い（不受領）ときは、ロット番号が空。
 */
public record 記録した入荷(String 入荷番号, String 受領区分, String ロット番号, String 保管場所) {
}
