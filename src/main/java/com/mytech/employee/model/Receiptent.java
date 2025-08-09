package com.mytech.employee.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="recipients")
public class Receiptent {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	
	 private Long id;

    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String company;

    private boolean sent = false;

    private LocalDateTime createdAt = LocalDateTime.now();
	
}
