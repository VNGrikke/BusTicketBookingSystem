package com.ra.base_spring_boot.repository.paymentProvider;

import com.ra.base_spring_boot.model.entity.PaymentProvider;
import com.ra.base_spring_boot.model.enums.PaymentProviderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PaymentProviderRepository extends JpaRepository<PaymentProvider, Integer> {
    Optional<PaymentProvider> findByProviderName(String providerName);
    boolean existsByProviderNameAndIdNot(String providerName, Integer id);
    Page<PaymentProvider> findByStatus(PaymentProviderStatus status, Pageable pageable);

    @Query("SELECT p FROM PaymentProvider p WHERE LOWER(p.providerName) LIKE LOWER(CONCAT('%', :kw, '%'))")
    Page<PaymentProvider> searchByName(@Param("kw") String keyword, Pageable pageable);

    @Query("SELECT p FROM PaymentProvider p WHERE LOWER(p.providerName) LIKE LOWER(CONCAT('%', :kw, '%')) AND p.status = :status")
    Page<PaymentProvider> searchByNameAndStatus(@Param("kw") String keyword, @Param("status") PaymentProviderStatus status, Pageable pageable);

    @Query("select pp from PaymentProvider pp where pp.id=:id and pp.status='ENABLED'")
    Optional<PaymentProvider> findEnabledById(@Param("id") Integer id);
}

