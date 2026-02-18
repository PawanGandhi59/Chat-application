package com.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.FriendsEntity;

public interface FriendsRepository extends JpaRepository<FriendsEntity,Long> {

}
