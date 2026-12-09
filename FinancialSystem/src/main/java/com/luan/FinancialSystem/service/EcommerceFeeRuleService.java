package com.luan.FinancialSystem.service;

import com.luan.FinancialSystem.entity.Ecommerce;
import com.luan.FinancialSystem.entity.EcommerceFeeRule;
import com.luan.FinancialSystem.repository.EcommerceFeeRuleRepository;
import com.luan.FinancialSystem.repository.EcommerceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class EcommerceFeeRuleService {
    private final EcommerceFeeRuleRepository rules;
    private final EcommerceRepository ecommerces;
    private final AuthenticatedUserService authenticatedUserService;

    public EcommerceFeeRuleService(EcommerceFeeRuleRepository rules, EcommerceRepository ecommerces,
                                   AuthenticatedUserService authenticatedUserService) {
        this.rules = rules;
        this.ecommerces = ecommerces;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Transactional(readOnly = true)
    public List<RuleResponse> list(Long ecommerceId) {
        Long userId = authenticatedUserService.getLoggedUser().getId();
        ownedEcommerce(ecommerceId, userId);
        return rules.findByEcommerceIdAndEcommerceUserIdOrderByPriorityAscIdAsc(ecommerceId, userId)
                .stream().map(RuleResponse::from).toList();
    }

    @Transactional
    public RuleResponse create(Long ecommerceId, RuleRequest request) {
        Ecommerce ecommerce = ownedEcommerce(ecommerceId, authenticatedUserService.getLoggedUser().getId());
        validate(request);
        EcommerceFeeRule rule = new EcommerceFeeRule();
        apply(rule, request, ecommerce);
        return RuleResponse.from(rules.save(rule));
    }

    @Transactional
    public RuleResponse update(Long ecommerceId, Long ruleId, RuleRequest request) {
        Long userId = authenticatedUserService.getLoggedUser().getId();
        EcommerceFeeRule rule = rules.findByIdAndEcommerceIdAndEcommerceUserId(ruleId, ecommerceId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Regra nao encontrada."));
        validate(request);
        apply(rule, request, rule.getEcommerce());
        return RuleResponse.from(rules.save(rule));
    }

    @Transactional
    public void delete(Long ecommerceId, Long ruleId) {
        Long userId = authenticatedUserService.getLoggedUser().getId();
        if (!rules.findByIdAndEcommerceIdAndEcommerceUserId(ruleId, ecommerceId, userId).isPresent())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Regra nao encontrada.");
        rules.deleteByIdAndEcommerceIdAndEcommerceUserId(ruleId, ecommerceId, userId);
    }

    private Ecommerce ownedEcommerce(Long id, Long userId) {
        return ecommerces.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ecommerce nao encontrado."));
    }

    private void validate(RuleRequest request) {
        if (request == null || request.name() == null || request.name().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o nome da regra.");
        if (request.name().trim().length() > 120 || request.priority() == null || request.priority() < 0 ||
                request.rate() == null || request.fixedRate() == null || request.rate().signum() < 0 || request.fixedRate().signum() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valores da regra invalidos.");
        if (request.minPrice() != null && request.minPrice().signum() < 0 ||
                request.maxPrice() != null && request.maxPrice().signum() < 0 ||
                request.minPrice() != null && request.maxPrice() != null && request.minPrice().compareTo(request.maxPrice()) > 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Faixa de preco invalida.");
        if (request.minWeightGrams() != null && request.minWeightGrams() < 0 ||
                request.maxWeightGrams() != null && request.maxWeightGrams() < 0 ||
                request.minWeightGrams() != null && request.maxWeightGrams() != null && request.minWeightGrams() > request.maxWeightGrams())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Faixa de peso invalida.");
        if (request.minPrice() == null && request.maxPrice() == null &&
                request.minWeightGrams() == null && request.maxWeightGrams() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe ao menos uma condicao de preco ou peso.");
    }

    private void apply(EcommerceFeeRule rule, RuleRequest request, Ecommerce ecommerce) {
        rule.setEcommerce(ecommerce);
        rule.setName(request.name().trim());
        rule.setMinPrice(request.minPrice());
        rule.setMaxPrice(request.maxPrice());
        rule.setMinWeightGrams(request.minWeightGrams());
        rule.setMaxWeightGrams(request.maxWeightGrams());
        rule.setRate(request.rate());
        rule.setFixedRate(request.fixedRate());
        rule.setPriority(request.priority());
    }

    public record RuleRequest(String name, BigDecimal minPrice, BigDecimal maxPrice,
                              Integer minWeightGrams, Integer maxWeightGrams,
                              BigDecimal rate, BigDecimal fixedRate, Integer priority) {}

    public record RuleResponse(Long id, String name, BigDecimal minPrice, BigDecimal maxPrice,
                               Integer minWeightGrams, Integer maxWeightGrams,
                               BigDecimal rate, BigDecimal fixedRate, Integer priority) {
        static RuleResponse from(EcommerceFeeRule rule) {
            return new RuleResponse(rule.getId(), rule.getName(), rule.getMinPrice(), rule.getMaxPrice(),
                    rule.getMinWeightGrams(), rule.getMaxWeightGrams(), rule.getRate(), rule.getFixedRate(), rule.getPriority());
        }
    }
}
