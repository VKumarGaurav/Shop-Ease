package com.ecomm.shopEase.repository;

import com.ecomm.shopEase.entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    /**
     * Find all payment methods belonging to a specific user.
     * @param userId ID of the user
     * @return List of Payment Methods
     */
    List<PaymentMethod> findByUserId(Long userId);

    /**
     * Find the default payment method for a user.
     * @param userId ID of the user
     * @return PaymentMethod entity
     */
    PaymentMethod findByUserIdAndIsDefaultTrue(Long userId);
}

