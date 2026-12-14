package com.banking.core.repository;

import com.banking.core.entity.InvestmentPortfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvestmentPortfolioRepository extends JpaRepository<InvestmentPortfolio, Long> {
    List<InvestmentPortfolio> findByCustomerId(Long customerId);
}
