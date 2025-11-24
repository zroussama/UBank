package com.banking.core.service;

public interface ISavingsInterestScheduler {

    /**
     * Automated task to post monthly interest to all eligible savings accounts.
     * Should run on the first day of every month.
     */
    void scheduleMonthlyInterestPosting();
}
