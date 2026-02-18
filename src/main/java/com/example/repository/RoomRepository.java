package com.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.RoomEntity;

public interface RoomRepository extends JpaRepository<RoomEntity,Long>{

}
