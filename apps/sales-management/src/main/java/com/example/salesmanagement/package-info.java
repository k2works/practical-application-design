/**
 * B 社の販売管理システム。
 *
 * <p>業務のコンテキストごとのパッケージに分けたモジュラーモノリスで、各コンテキストはドメインを中心にした層を持つ。
 * データベースの設計は、参照資料の規約に従う。
 */
@根拠(adr = {"005", "006"})
@MustSee(topic = MustSee.題材.アーキテクチャ,
        description = "コンテキストごとのパッケージと、ドメインを中心にした層。その構成にした理由は、下の ADR にある。")
package com.example.salesmanagement;

import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import com.example.salesmanagement.shared.annotation.livingdocument.根拠;

