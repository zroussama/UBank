package com.banking.core.repository;

import com.banking.core.entity.RevenueEntry;
import com.banking.core.entity.RevenueType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface RevenueRepository extends JpaRepository<RevenueEntry, Long> {
    List<RevenueEntry> findByDateRecordedBetween(LocalDate startDate, LocalDate endDate);

    List<RevenueEntry> findByType(RevenueType type);

    List<RevenueEntry> findByCountry(String country);

    @Query("SELECT SUM(r.amount) FROM RevenueEntry r WHERE r.country = :country AND r.dateRecorded BETWEEN :startDate AND :endDate")
    BigDecimal sumRevenueByCountryAndDateRange(@Param("country") String country,
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT r.type, SUM(r.amount) FROM RevenueEntry r GROUP BY r.type")
    List<Object[]> sumRevenueByType();
}
