package com.luan.FinancialSystem.repository;

import com.luan.FinancialSystem.entity.EcommerceFeeRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EcommerceFeeRuleRepository extends JpaRepository<EcommerceFeeRule, Long> {
    List<EcommerceFeeRule> findByEcommerceIdAndEcommerceUserIdOrderByPriorityAscIdAsc(Long ecommerceId, Long userId);
    Optional<EcommerceFeeRule> findByIdAndEcommerceIdAndEcommerceUserId(Long id, Long ecommerceId, Long userId);
    void deleteByIdAndEcommerceIdAndEcommerceUserId(Long id, Long ecommerceId, Long userId);
}
