package com.example.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.RoomMembersEntity;

public interface RoomMembersRepository extends JpaRepository<RoomMembersEntity,Long>{
	Boolean existsByRoomIdAndUserId(Long roomId,Long userId);
}
