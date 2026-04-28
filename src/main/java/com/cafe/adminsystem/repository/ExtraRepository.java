package com.cafe.adminsystem.repository;

import com.cafe.adminsystem.entity.Extra;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExtraRepository extends JpaRepository<Extra, Long> {
	boolean existsByNameIgnoreCase(String name);
}

