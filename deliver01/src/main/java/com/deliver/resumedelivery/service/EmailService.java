package com.deliver.resumedelivery.service;

import com.deliver.resumedelivery.entity.Company;
import com.deliver.resumedelivery.entity.Resume;
import com.deliver.resumedelivery.repository.CompanyRepository;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final CompanyRepository companyRepository;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Transactional
    public void sendResumeEmail(Long resumeId, Resume resume) {
        try {
            Company company = companyRepository.findById(resume.getCompanyId())
                    .orElseThrow(() -> new RuntimeException("公司不存在"));

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(company.getEmail());
            helper.setFrom(fromEmail);
            helper.setSubject("【简历投递】" + resume.getName() + " - " + 
                             (resume.getPosition() != null ? resume.getPosition() : "应聘职位"));

            String emailContent = buildEmailContent(resume, company);
            helper.setText(emailContent, true);

            File file = new File(resume.getFilePath());
            if (file.exists()) {
                FileSystemResource fileResource = new FileSystemResource(file);
                helper.addAttachment(file.getName(), fileResource);
            }

            mailSender.send(message);
            log.info("简历邮件发送成功: {} -> {}", resume.getName(), company.getEmail());
        } catch (Exception e) {
            log.error("简历邮件发送失败: {}", e.getMessage(), e);
            throw new RuntimeException("邮件发送失败: " + e.getMessage());
        }
    }

    @Transactional
    public void sendResumeToCompany(Long resumeId, Resume resume, Long companyId) {
        try {
            Company company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new RuntimeException("公司不存在"));

            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                helper.setTo(company.getEmail());
                helper.setFrom(fromEmail);
                helper.setSubject("【简历投递】" + resume.getName() + " - " + 
                                         (resume.getPosition() != null ? resume.getPosition() : "应聘职位"));

                String emailContent = buildEmailContent(resume, company);
                helper.setText(emailContent, true);

                File file = new File(resume.getFilePath());
                if (file.exists() && file.isFile() && file.length() > 0) {
                    String attachmentName = resume.getFileName();
                    if (attachmentName == null || attachmentName.isEmpty()) {
                        attachmentName = "resume.pdf";
                    }
                    
                    String fileExtension = "";
                    int dotIndex = attachmentName.lastIndexOf('.');
                    if (dotIndex > 0) {
                        fileExtension = attachmentName.substring(dotIndex);
                    }
                    
                    String cleanFileName = "resume_" + resume.getId() + fileExtension;
                    
                    FileSystemResource fileResource = new FileSystemResource(file);
                    helper.addAttachment(cleanFileName, fileResource);
                    log.info("添加附件: {} -> 文件: {}", cleanFileName, file.getAbsolutePath());
                } else {
                    log.warn("文件不存在或无效: {}", file.getAbsolutePath());
                }

                mailSender.send(message);
                log.info("简历邮件发送成功: {} -> {}", resume.getName(), company.getEmail());
            } catch (Exception e) {
                log.error("发送到公司 {} 失败: {}", company.getName(), e.getMessage());
            }
        } catch (Exception e) {
            log.error("发送简历邮件失败: {}", e.getMessage(), e);
            throw new RuntimeException("邮件发送失败: " + e.getMessage());
        }
    }

    private String buildEmailContent(Resume resume, Company company) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        StringBuilder content = new StringBuilder();
        content.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        content.append("<style>body{font-family:Arial,sans-serif;line-height:1.6;color:#333;}");
        content.append(".container{max-width:600px;margin:0 auto;padding:20px;}");
        content.append(".header{background:#4CAF50;color:white;padding:20px;text-align:center;border-radius:5px 5px 0 0;}");
        content.append(".content{background:#f9f9f9;padding:20px;border-radius:0 0 5px 5px;}");
        content.append(".info-item{margin:10px 0;padding:10px;background:white;border-left:4px solid #4CAF50;}");
        content.append(".label{font-weight:bold;color:#4CAF50;}</style></head><body>");
        content.append("<div class='container'>");
        content.append("<div class='header'><h2>新简历投递</h2></div>");
        content.append("<div class='content'>");
        content.append("<p><strong>尊敬的").append(company.getName()).append("HR：</strong></p>");
        content.append("<p>您收到一份新的简历投递，详细信息如下：</p>");
        
        content.append("<div class='info-item'>");
        content.append("<span class='label'>姓名：</span>").append(resume.getName()).append("<br>");
        content.append("<span class='label'>电话：</span>").append(resume.getPhone()).append("<br>");
        content.append("<span class='label'>邮箱：</span>").append(resume.getEmail()).append("<br>");
        if (resume.getPosition() != null) {
            content.append("<span class='label'>应聘职位：</span>").append(resume.getPosition()).append("<br>");
        }
        if (resume.getEducation() != null) {
            content.append("<span class='label'>学历：</span>").append(resume.getEducation()).append("<br>");
        }
        content.append("</div>");
        
        if (resume.getExperience() != null && !resume.getExperience().isEmpty()) {
            content.append("<div class='info-item'>");
            content.append("<span class='label'>工作经历：</span><br>").append(resume.getExperience().replace("\n", "<br>"));
            content.append("</div>");
        }
        
        if (resume.getSkills() != null && !resume.getSkills().isEmpty()) {
            content.append("<div class='info-item'>");
            content.append("<span class='label'>技能特长：</span><br>").append(resume.getSkills());
            content.append("</div>");
        }
        
        content.append("<p style='margin-top:20px;color:#666;font-size:12px;'>");
        content.append("投递时间：").append(resume.getCreatedAt().format(formatter));
        content.append("</p>");
        content.append("<p style='margin-top:20px;'>请查看附件中的详细简历文件。</p>");
        content.append("</div></div></body></html>");
        
        return content.toString();
    }
}
