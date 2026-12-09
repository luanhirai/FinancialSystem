package com.luan.FinancialSystem.controller;

import com.luan.FinancialSystem.service.EcommerceFeeRuleService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ecommerce/{ecommerceId}/fee-rules")
public class EcommerceFeeRuleController {
    private final EcommerceFeeRuleService service;

    public EcommerceFeeRuleController(EcommerceFeeRuleService service) { this.service = service; }

    @GetMapping
    public List<EcommerceFeeRuleService.RuleResponse> list(@PathVariable Long ecommerceId) {
        return service.list(ecommerceId);
    }

    @PostMapping
    public EcommerceFeeRuleService.RuleResponse create(@PathVariable Long ecommerceId,
                                                       @RequestBody EcommerceFeeRuleService.RuleRequest request) {
        return service.create(ecommerceId, request);
    }

    @PutMapping("/{ruleId}")
    public EcommerceFeeRuleService.RuleResponse update(@PathVariable Long ecommerceId, @PathVariable Long ruleId,
                                                       @RequestBody EcommerceFeeRuleService.RuleRequest request) {
        return service.update(ecommerceId, ruleId, request);
    }

    @DeleteMapping("/{ruleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long ecommerceId, @PathVariable Long ruleId) {
        service.delete(ecommerceId, ruleId);
    }
}
