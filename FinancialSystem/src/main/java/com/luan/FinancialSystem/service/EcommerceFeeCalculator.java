package com.luan.FinancialSystem.service;

import com.luan.FinancialSystem.entity.Ecommerce;
import com.luan.FinancialSystem.entity.EcommerceFeeRule;
import com.luan.FinancialSystem.repository.EcommerceFeeRuleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class EcommerceFeeCalculator {
    private final EcommerceFeeRuleRepository rules;

    public EcommerceFeeCalculator() { this.rules = null; }
    public EcommerceFeeCalculator(EcommerceFeeRuleRepository rules) { this.rules = rules; }

    public boolean hasRules(Ecommerce ecommerce) {
        return rules != null && !rules.findByEcommerceIdAndEcommerceUserIdOrderByPriorityAscIdAsc(
                ecommerce.getId(), ecommerce.getUser().getId()).isEmpty();
    }

    public Fee calculate(Ecommerce ecommerce, BigDecimal gross, BigDecimal units, List<Item> items) {
        List<EcommerceFeeRule> configured = rules == null ? List.of() : rules.findByEcommerceIdAndEcommerceUserIdOrderByPriorityAscIdAsc(
                ecommerce.getId(), ecommerce.getUser().getId());
        if (configured.isEmpty()) {
            if (ecommerce.getRate() == null || ecommerce.getFixed_rate() == null || ecommerce.getRate() < 0 || ecommerce.getFixed_rate() < 0)
                throw new IllegalStateException("Cadastre as taxas percentual e fixa do ecommerce.");
            BigDecimal percentage = money(gross.multiply(decimal(ecommerce.getRate())).divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP));
            BigDecimal fixed = money(units.multiply(decimal(ecommerce.getFixed_rate())));
            return new Fee(percentage, fixed);
        }

        BigDecimal percentage = BigDecimal.ZERO;
        BigDecimal fixed = BigDecimal.ZERO;
        for (Item item : items) {
            EcommerceFeeRule matching = configured.stream().filter(rule -> matches(rule, item)).findFirst()
                    .orElseThrow(() -> new IllegalStateException("Nenhuma regra de taxa corresponde ao produto " + item.productName() + "."));
            BigDecimal quantity = item.quantity();
            if (item.unitPrice() == null) throw new IllegalStateException("Preco indisponivel para calcular a regra do produto " + item.productName() + ".");
            percentage = percentage.add(money(item.unitPrice().multiply(quantity)
                    .multiply(matching.getRate()).divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP)));
            fixed = fixed.add(money(matching.getFixedRate().multiply(quantity)));
        }
        return new Fee(money(percentage), money(fixed));
    }

    private boolean matches(EcommerceFeeRule rule, Item item) {
        if (rule.getMinPrice() != null && item.unitPrice().compareTo(rule.getMinPrice()) < 0) return false;
        if (rule.getMaxPrice() != null && item.unitPrice().compareTo(rule.getMaxPrice()) > 0) return false;
        if ((rule.getMinWeightGrams() != null || rule.getMaxWeightGrams() != null) && item.weightGrams() == null) return false;
        return (rule.getMinWeightGrams() == null || item.weightGrams() >= rule.getMinWeightGrams()) &&
                (rule.getMaxWeightGrams() == null || item.weightGrams() <= rule.getMaxWeightGrams());
    }

    private BigDecimal decimal(Number value) { return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString()); }
    private BigDecimal money(BigDecimal value) { return value.setScale(2, RoundingMode.HALF_UP); }

    public record Item(String productName, BigDecimal unitPrice, BigDecimal quantity, Integer weightGrams) {}
    public record Fee(BigDecimal percentage, BigDecimal fixed) {}
}
