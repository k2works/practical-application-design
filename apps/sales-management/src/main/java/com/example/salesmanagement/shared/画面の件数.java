package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * メニューの項目に添える件数（たとえば、未読の通知の数）。件数を持つコンテキストが実装し、メニューは、その中身を知らない。
 */
@Service
public interface 画面の件数 {

    /** 件数を添える画面のパス。 */
    String パス();

    /** 利用者にとっての件数。 */
    int 件数(String ログインID);
}
