package com.banking.core.repository;

import com.banking.core.entity.CustomerCreditProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerCreditProfileRepository extends JpaRepository<CustomerCreditProfile, Long> {

    Optional<CustomerCreditProfile> findByCustomerId(Long customerId);
}
