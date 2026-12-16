package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.proposal.application.提案の記録;
import com.example.salesmanagement.proposal.application.提案への反応の追記;
import com.example.salesmanagement.proposal.application.顧客の提案履歴の照会;
import com.example.salesmanagement.proposal.domain.提案番号;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 提案の API。提案の記録、反応の追記、顧客の提案履歴（US-16、09）。 */
@RestController
@RequestMapping("/api/v1/proposals")
public class 提案API {

    private final 提案の記録 記録;
    private final 提案への反応の追記 追記;
    private final 顧客の提案履歴の照会 履歴照会;

    public 提案API(提案の記録 記録, 提案への反応の追記 追記, 顧客の提案履歴の照会 履歴) {
        this.記録 = 記録;
        this.追記 = 追記;
        this.履歴照会 = 履歴;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> 記録する(@RequestBody 提案の要求 要求) {
        return Map.of("proposalNumber", 記録.記録する(要求.依頼()).値());
    }

    @PostMapping("/{number}/reactions")
    @ResponseStatus(HttpStatus.CREATED)
    public void 追記する(@PathVariable String number, @RequestBody 反応の追記の要求 要求) {
        追記.追記する(new 提案番号(number), 要求.記録(), 要求.追記要求ID());
    }

    /** 新しい順。 */
    @GetMapping
    public List<提案の表示> 履歴(@RequestParam String customer) {
        return 履歴照会.照会する(new 顧客番号(customer)).stream().map(提案の表示::から).toList();
    }
}
