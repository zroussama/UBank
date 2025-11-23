package com.banking.core.service;

import com.banking.core.entity.BankBranch;
import java.util.List;

public interface IBankBranchService {
    BankBranch createBranch(String name, String address);

    BankBranch getBranch(Long id);

    List<BankBranch> getAllBranches();
}
