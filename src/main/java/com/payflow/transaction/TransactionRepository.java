package com.payflow.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByReference(String reference);

    @Query(value = """
            SELECT t.* FROM transactions t
            LEFT JOIN wallets sw ON sw.id = t.sender_wallet_id
            LEFT JOIN wallets rw ON rw.id = t.receiver_wallet_id
            WHERE (sw.user_id = :userId OR rw.user_id = :userId)
            AND (CAST(:type AS varchar) IS NULL OR t.type = CAST(:type AS varchar))
            AND (CAST(:status AS varchar) IS NULL OR t.status = CAST(:status AS varchar))
            AND (CAST(:from AS timestamp with time zone) IS NULL OR t.created_at >= CAST(:from AS timestamp with time zone))
            AND (CAST(:to AS timestamp with time zone) IS NULL OR t.created_at <= CAST(:to AS timestamp with time zone))
            ORDER BY t.created_at DESC
            """,
            countQuery = """
            SELECT count(*) FROM transactions t
            LEFT JOIN wallets sw ON sw.id = t.sender_wallet_id
            LEFT JOIN wallets rw ON rw.id = t.receiver_wallet_id
            WHERE (sw.user_id = :userId OR rw.user_id = :userId)
            AND (CAST(:type AS varchar) IS NULL OR t.type = CAST(:type AS varchar))
            AND (CAST(:status AS varchar) IS NULL OR t.status = CAST(:status AS varchar))
            AND (CAST(:from AS timestamp with time zone) IS NULL OR t.created_at >= CAST(:from AS timestamp with time zone))
            AND (CAST(:to AS timestamp with time zone) IS NULL OR t.created_at <= CAST(:to AS timestamp with time zone))
            """,
            nativeQuery = true)
    Page<Transaction> findUserTransactions(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("status") TransactionStatus status,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable);
}