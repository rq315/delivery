package com.deliver.resumedelivery.service;

import com.deliver.resumedelivery.entity.Company;
import com.deliver.resumedelivery.entity.Resume;
import com.deliver.resumedelivery.repository.CompanyRepository;
import com.deliver.resumedelivery.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final CompanyRepository companyRepository;
    private final EmailService emailService;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Transactional
    public Resume submitResume(Long companyId, String name, String phone, String email,
                               String position, String education, String experience,
                               String skills, MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        String fileExtension = fileName.substring(fileName.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + fileExtension;
        
        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativePath = datePath + "/" + newFileName;
        String fullPath = uploadPath + relativePath;
        
        Path filePath = Paths.get(fullPath);
        Files.createDirectories(filePath.getParent());
        file.transferTo(filePath.toFile());

        Resume resume = new Resume();
        resume.setCompanyId(companyId);
        resume.setName(name);
        resume.setPhone(phone);
        resume.setEmail(email);
        resume.setPosition(position);
        resume.setEducation(education);
        resume.setExperience(experience);
        resume.setSkills(skills);
        resume.setFilePath(fullPath);
        resume.setFileName(fileName);
        resume.setFileSize(file.getSize());

        Resume savedResume = resumeRepository.save(resume);
        
        try {
            emailService.sendResumeToCompany(savedResume.getId(), savedResume, companyId);
        } catch (Exception e) {
            log.error("邮件发送失败，但简历已保存: {}", e.getMessage());
        }

        return savedResume;
    }

    public List<Resume> getResumesByCompany(Long companyId) {
        return resumeRepository.findByCompanyIdOrderByCreatedAtDesc(companyId);
    }

    public List<Resume> getAllResumes() {
        return resumeRepository.findAllByOrderByCreatedAtDesc();
    }

    public Resume getResumeById(Long id) {
        return resumeRepository.findById(id).orElse(null);
    }
}
