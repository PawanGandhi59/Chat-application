package com.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.UsersEntity;
import java.util.List;
import java.util.Optional;


public interface UserRepository extends JpaRepository<UsersEntity,Long> {
	Optional<UsersEntity> findByNumber(String number);
}
