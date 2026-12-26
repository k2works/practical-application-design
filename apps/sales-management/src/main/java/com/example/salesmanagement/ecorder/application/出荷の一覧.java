package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文の要約の一覧;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 出荷の画面に出す 4 つの一覧。引当の対象、顧客待ち（顧客統合へ）、引当済（出荷指示できる）、梱包（出荷指示済）。 */
@ValueObject
public record 出荷の一覧(EC注文の要約の一覧 対象, EC注文の要約の一覧 顧客待ち, EC注文の要約の一覧 引当済, EC注文の要約の一覧 梱包) {
}
