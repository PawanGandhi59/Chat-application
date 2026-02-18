package com.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.entity.RequestEntity;
import com.example.entity.UsersEntity;
import java.util.List;
import java.util.Optional;

import com.example.entity.RequestStatus;


public interface RequestRepository extends JpaRepository<RequestEntity,Long> {
	Optional<RequestEntity> findBySenderIdAndReceiverIdAndStatus(Long senderId, Long recieverId, RequestStatus status);
	Optional<RequestEntity> findByIdAndStatus(Long id, RequestStatus status);
	@Query("""
		    SELECT COUNT(r) > 0
		    FROM RequestEntity r
		    WHERE r.status = 'ACCEPTED'
		      AND (
		            (r.sender.id = :u1 AND r.receiver.id = :u2)
		         OR (r.sender.id = :u2 AND r.receiver.id = :u1)
		      )
		""")
		boolean areFriends(Long u1, Long u2);

}
