package com.deliver.resumedelivery.controller;

import com.deliver.resumedelivery.entity.Resume;
import com.deliver.resumedelivery.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping("/submit")
    public ResponseEntity<Map<String, Object>> submitResume(
            @RequestParam Long companyIds,
            @RequestParam String name,
            @RequestParam String phone,
            @RequestParam String email,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String education,
            @RequestParam(required = false) String experience,
            @RequestParam(required = false) String skills,
            @RequestParam MultipartFile file) {
        
        try {
            Resume resume = resumeService.submitResume(companyIds, name, phone, email, 
                    position, education, experience, skills, file);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "简历提交成功，已发送至公司邮箱");
            response.put("data", resume);
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "文件上传失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<Resume>> getResumesByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(resumeService.getResumesByCompany(companyId));
    }

    @GetMapping
    public ResponseEntity<List<Resume>> getAllResumes() {
        return ResponseEntity.ok(resumeService.getAllResumes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resume> getResumeById(@PathVariable Long id) {
        Resume resume = resumeService.getResumeById(id);
        if (resume == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(resume);
    }
}
