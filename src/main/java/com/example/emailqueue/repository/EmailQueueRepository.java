package com.example.emailqueue.repository;

import com.example.emailqueue.entity.EmailQueue;
import com.example.emailqueue.entity.EmailStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmailQueueRepository extends JpaRepository<EmailQueue, Long> {

    List<EmailQueue> findTop10ByStatusOrderByCreatedAtAsc(EmailStatus status);
}
