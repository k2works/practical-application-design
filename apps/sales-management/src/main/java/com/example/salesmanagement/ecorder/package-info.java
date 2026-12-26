/**
 * EC 注文。
 * 外部の EC から来る注文を取り込み、EC の商品コードを本システムの商品に結び、EC 顧客を既存の顧客に統合する。
 */
@根拠(adr = {"003", "023"})
@BoundedContext
package com.example.salesmanagement.ecorder;

import com.example.salesmanagement.shared.annotation.livingdocument.根拠;
import org.jmolecules.ddd.annotation.BoundedContext;
