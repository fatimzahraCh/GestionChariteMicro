package com.ecom.donservice.repository;

import com.ecom.donservice.entity.Don;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DonRepository extends JpaRepository<Don, Long> {

    Optional<Don> findDonByIdempotencyKey(String idempotencyKey);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select d from Don d where d.id = :id")
    Optional<Don> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}