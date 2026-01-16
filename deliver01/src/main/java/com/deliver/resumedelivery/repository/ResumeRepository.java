package com.deliver.resumedelivery.repository;

import com.deliver.resumedelivery.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    List<Resume> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    List<Resume> findAllByOrderByCreatedAtDesc();
}
