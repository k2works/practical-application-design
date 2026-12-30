package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳の分類;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * 訂正の経緯。
 * この仕訳を作った訂正と、この仕訳が受けた訂正。黒伝を訂正すると、両方がある。
 */
public record 訂正の経緯(Optional<訂正の説明> 作った訂正, Optional<訂正の説明> 受けた訂正, 仕訳の分類 分類,
        boolean 期間は締め済) {

    public Stream<訂正の説明> 古い順() {
        return Stream.concat(作った訂正.stream(), 受けた訂正.stream());
    }

    public boolean 赤伝() {
        return 分類.赤伝();
    }

    public boolean 期首残高() {
        return 分類.期首残高である();
    }

    /** 期首残高は、複製すると通常の仕訳になり、残高に二重に入る。 */
    public boolean 複製できる() {
        return !分類.期首残高である();
    }

    /** 確定した仕訳について聞く。赤伝、締める前の期首残高、訂正済の仕訳は訂正できない。 */
    public boolean 訂正できる() {
        return 分類.訂正を断る理由(受けた訂正.isPresent(), 期間は締め済).isEmpty();
    }
}
