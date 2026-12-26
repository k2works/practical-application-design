package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.shipping.application.出荷の照会;
import com.example.productionmanagement.shipping.domain.出荷の状況;
import com.example.productionmanagement.shipping.domain.出荷状態;
import com.example.productionmanagement.shipping.domain.出荷番号;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

/** 出荷に付ける納品書（US-30）。何度でも出せる。取り消した出荷のものは出せない。 */
@Controller
public class 納品書画面 {

    private final 出荷の照会 照会;

    public 納品書画面(出荷の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping("/shipments/{number}/delivery-note")
    ModelAndView 出す(@PathVariable String number) {
        出荷の状況 状況 = 照会.一つ(new 出荷番号(number))
                .filter(一つ -> 一つ.状態() != 出荷状態.取消)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new ModelAndView("shipping/delivery-note")
                .addObject("shipment", 出荷の表示.作る(状況, 照会.製品()))
                .addObject("arrivesOn", 状況.届く予定日().toString());
    }
}
