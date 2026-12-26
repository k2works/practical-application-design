/**
 * EC 注文（アプリケーション層）。
 * 受信した注文を取り込み、冪等に扱い、対応表に無い商品があれば保留にするサービス。
 */
@ApplicationRing
package com.example.salesmanagement.ecorder.application;

import org.jmolecules.architecture.onion.simplified.ApplicationRing;
