package com.banking.core.repository;

import com.banking.core.entity.InvestmentOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvestmentOrderRepository extends JpaRepository<InvestmentOrder, Long> {
    List<InvestmentOrder> findByPortfolioIdOrderByExecutedAtDesc(Long portfolioId);
}
