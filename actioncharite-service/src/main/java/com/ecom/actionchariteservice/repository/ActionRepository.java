package com.ecom.actionchariteservice.repository;

import com.ecom.actionchariteservice.entity.ActionCharite;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionRepository extends JpaRepository<ActionCharite, Long> {
}