package com.girija.user.service.repository;

import com.girija.user.service.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // particular account ki history (latest first)
    List<Transaction> findByAccountIdOrderByTimestampDesc(Long accountId);
}
