package com.ServerCircuito.repository;

import com.ServerCircuito.model.Compra;
import com.ServerCircuito.model.User; // Added import for User
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List; // Added import for List
import java.util.Optional;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Long> {
    Optional<Compra> findByPaymentCode(String paymentCode);
    Optional<Compra> findByPaqueteIdAndUserId(Long paqueteId, Long userId);
    List<Compra> findByUser(User user); // Added findByUser method
}
