package com.banking.core.service.impl;

import com.banking.core.entity.BankBranch;
import com.banking.core.repository.BankBranchRepository;
import com.banking.core.service.IBankBranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BankBranchService implements IBankBranchService {

    private final BankBranchRepository bankBranchRepository;

    @Override
    public BankBranch createBranch(String name, String address) {
        BankBranch branch = BankBranch.builder()
                .name(name)
                .address(address)
                .build();
        return bankBranchRepository.save(branch);
    }

    @Override
    public BankBranch getBranch(Long id) {
        return bankBranchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Branch not found"));
    }

    @Override
    public List<BankBranch> getAllBranches() {
        return bankBranchRepository.findAll();
    }
}
