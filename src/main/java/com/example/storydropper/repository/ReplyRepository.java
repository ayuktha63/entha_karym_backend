package com.example.storydropper.repository;

import com.example.storydropper.domain.Reply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReplyRepository extends JpaRepository<Reply, Long> {
    List<Reply> findByStoryIdOrderByCreatedAtAsc(Long storyId);
    void deleteByCreatedAtBefore(LocalDateTime cutoffDate);
}
