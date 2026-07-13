package com.bank.transfer.frameworks.db;

import com.bank.transfer.frameworks.db.TransactionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TransactionJpaRepository extends JpaRepository<TransactionJpaEntity, UUID> {
}
