package com.banking.core.repository;

import com.banking.core.entity.InterestSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterestScheduleRepository extends JpaRepository<InterestSchedule, Long> {

    List<InterestSchedule> findBySavingsAccountId(Long savingsAccountId);

    @Query("SELECT i FROM InterestSchedule i WHERE i.posted = false")
    List<InterestSchedule> findPendingSchedules();

    @Query("SELECT i FROM InterestSchedule i WHERE i.savingsAccountId = ?1 AND i.posted = false")
    List<InterestSchedule> findPendingSchedulesByAccountId(Long savingsAccountId);
}
