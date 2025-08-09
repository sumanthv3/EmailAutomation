package com.mytech.employee.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mytech.employee.model.Receiptent;

public interface ReceiptentRepository extends JpaRepository<Receiptent, Long>{
	boolean existsByEmail(String email);

}
