package com.banking.core.controller;

import com.banking.core.dto.BankBranchRequestDto;
import com.banking.core.entity.BankBranch;
import com.banking.core.service.IBankBranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/branches")
@RequiredArgsConstructor
public class BankBranchController {

    private final IBankBranchService bankBranchService;

    @PostMapping
    public BankBranch createBranch(@RequestBody BankBranchRequestDto branch) {
        return bankBranchService.createBranch(branch.getName(), branch.getAddress());
    }

    @GetMapping("/{id}")
    public BankBranch getBranch(@PathVariable Long id) {
        return bankBranchService.getBranch(id);
    }

    @GetMapping
    public List<BankBranch> getAllBranches() {
        return bankBranchService.getAllBranches();
    }
}
