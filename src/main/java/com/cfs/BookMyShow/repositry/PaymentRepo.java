package com.cfs.BookMyShow.repositry;

import com.cfs.BookMyShow.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepo extends JpaRepository<Payment,Long> {
   Optional<Payment> findByTransactionId(String paymentid);
}
