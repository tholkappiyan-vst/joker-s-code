package com.sodak.platform.module.admin.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.AuditLog;
import com.sodak.platform.domain.entity.Company;
import com.sodak.platform.domain.entity.Role;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.domain.repository.AuditLogRepository;
import com.sodak.platform.domain.repository.CompanyRepository;
import com.sodak.platform.domain.repository.RoleRepository;
import com.sodak.platform.domain.repository.UserRepository;
import com.sodak.platform.module.admin.dto.AdminUserDto;
import com.sodak.platform.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuditLogRepository auditLogRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public ApiResponse<PageResponse<AdminUserDto>> listUsers(int page, int size, String status, Boolean includeDeleted, JwtUserDetails currentUser) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<User> userPage;
        if (status != null) {
            User.AccountStatus accountStatus = User.AccountStatus.valueOf(status.toUpperCase());
            if (Boolean.TRUE.equals(includeDeleted)) {
                userPage = userRepository.findByAccountStatus(accountStatus, pageable);
            } else {
                userPage = userRepository.findByAccountStatusAndDeletedAtIsNull(accountStatus, pageable);
            }
        } else {
            if (Boolean.TRUE.equals(includeDeleted)) {
                userPage = userRepository.findAll(pageable);
            } else {
                userPage = userRepository.findByDeletedAtIsNull(pageable);
            }
        }

        PageResponse<AdminUserDto> response = PageResponse.of(userPage.map(AdminUserDto::from));
        return ApiResponse.success(response);
    }

    public ApiResponse<PageResponse<AdminUserDto>> listPendingUsers(int page, int size, JwtUserDetails currentUser) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> userPage = userRepository.findByAccountStatusAndDeletedAtIsNull(User.AccountStatus.PENDING, pageable);
        PageResponse<AdminUserDto> response = PageResponse.of(userPage.map(AdminUserDto::from));
        return ApiResponse.success(response);
    }

    @Transactional
    public ApiResponse<Void> approveUser(Long userId, JwtUserDetails currentUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));

        if (user.getAccountStatus() != User.AccountStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS", "User is not in pending status");
        }

        user.setAccountStatus(User.AccountStatus.ACTIVE);
        user.setApprovedBy(currentUser.getUserId());
        user.setApprovedAt(Instant.now());
        user.setRejectionReason(null);
        userRepository.save(user);

        // Audit log
        AuditLog auditLog = AuditLog.builder()
                .actor(currentUser.getUserId() != null ? User.builder().userId(currentUser.getUserId()).build() : null)
                .action("APPROVE_USER")
                .targetType("USER")
                .targetId(userId.toString())
                .details("{\"approvedBy\":" + currentUser.getUserId() + "}")
                .build();
        auditLogRepository.save(auditLog);

        log.info("User {} approved by admin {}", userId, currentUser.getUserId());
        return ApiResponse.success(null, "User approved successfully");
    }

    @Transactional
    public ApiResponse<Void> rejectUser(Long userId, String rejectionReason, JwtUserDetails currentUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));

        if (user.getAccountStatus() != User.AccountStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS", "User is not in pending status");
        }

        user.setAccountStatus(User.AccountStatus.DISABLED);
        user.setRejectedBy(currentUser.getUserId());
        user.setRejectedAt(Instant.now());
        user.setRejectionReason(rejectionReason);
        userRepository.save(user);

        // Audit log
        AuditLog auditLog = AuditLog.builder()
                .actor(currentUser.getUserId() != null ? User.builder().userId(currentUser.getUserId()).build() : null)
                .action("REJECT_USER")
                .targetType("USER")
                .targetId(userId.toString())
                .details("{\"rejectedBy\":" + currentUser.getUserId() + ",\"rejectionReason\":\"" + rejectionReason + "\"}")
                .build();
        auditLogRepository.save(auditLog);

        log.info("User {} rejected by admin {}: {}", userId, currentUser.getUserId(), rejectionReason);
        return ApiResponse.success(null, "User rejected successfully");
    }

    @Transactional
    public ApiResponse<Void> assignRole(Long userId, String roleName, JwtUserDetails currentUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));

        Role role = roleRepository.findByRoleName(Role.RoleName.valueOf(roleName.toUpperCase()))
                .orElseThrow(() -> new BusinessException("ROLE_NOT_FOUND", "Role not found: " + roleName));

        if (!user.getRoles().contains(role)) {
            user.getRoles().add(role);
            userRepository.save(user);

            // Audit log
            AuditLog auditLog = AuditLog.builder()
                    .actor(currentUser.getUserId() != null ? User.builder().userId(currentUser.getUserId()).build() : null)
                    .action("ASSIGN_ROLE")
                    .targetType("USER")
                    .targetId(userId.toString())
                    .details("{\"role\":\"" + roleName + "\",\"assignedBy\":" + currentUser.getUserId() + "}")
                    .build();
            auditLogRepository.save(auditLog);

            log.info("Role {} assigned to user {} by admin {}", roleName, userId, currentUser.getUserId());
        }

        return ApiResponse.success(null, "Role assigned successfully");
    }

    @Transactional
    public ApiResponse<Void> disableUser(Long userId, JwtUserDetails currentUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));

        if (user.getAccountStatus() == User.AccountStatus.DISABLED && user.getDeletedAt() != null) {
            throw new BusinessException("ALREADY_DISABLED", "User is already disabled");
        }

        user.setAccountStatus(User.AccountStatus.DISABLED);
        user.setDeletedAt(Instant.now());
        userRepository.save(user);

        // Audit log
        AuditLog auditLog = AuditLog.builder()
                .actor(currentUser.getUserId() != null ? User.builder().userId(currentUser.getUserId()).build() : null)
                .action("DISABLE_USER")
                .targetType("USER")
                .targetId(userId.toString())
                .details("{\"disabledBy\":" + currentUser.getUserId() + "}")
                .build();
        auditLogRepository.save(auditLog);

        log.info("User {} disabled by admin {}", userId, currentUser.getUserId());
        return ApiResponse.success(null, "User disabled successfully");
    }

    @Transactional
    public ApiResponse<Void> importCompanies(String fileData, JwtUserDetails currentUser) {
        // Parse CSV data (base64 encoded or plain text)
        List<CompanyImportDto> companies = parseCompaniesCsv(fileData);

        int created = 0;
        int updated = 0;
        List<String> errors = new ArrayList<>();

        for (CompanyImportDto dto : companies) {
            try {
                Company company = companyRepository.findBySlug(dto.getSlug())
                        .orElseGet(() -> companyRepository.findByCompanyName(dto.getCompanyName())
                                .orElse(null));

                if (company == null) {
                    company = new Company();
                    company.setCompanyName(dto.getCompanyName());
                    company.setSlug(dto.getSlug());
                    company.setLogoUrl(dto.getLogoUrl());
                    company.setStatus(Company.CompanyStatus.ACTIVE);
                    companyRepository.save(company);
                    created++;
                } else {
                    company.setCompanyName(dto.getCompanyName());
                    company.setLogoUrl(dto.getLogoUrl());
                    company.setStatus(Company.CompanyStatus.ACTIVE);
                    companyRepository.save(company);
                    updated++;
                }
            } catch (Exception e) {
                errors.add("Failed to import " + dto.getCompanyName() + ": " + e.getMessage());
                log.error("Error importing company: {}", dto.getCompanyName(), e);
            }
        }

        // Audit log
        AuditLog auditLog = AuditLog.builder()
                .actor(currentUser.getUserId() != null ? User.builder().userId(currentUser.getUserId()).build() : null)
                .action("IMPORT_COMPANIES")
                .targetType("COMPANY")
                .targetId("BATCH")
                .details(String.format("{\"importedBy\":%d,\"created\":%d,\"updated\":%d,\"errors\":%d}",
                        currentUser.getUserId(), created, updated, errors.size()))
                .build();
        auditLogRepository.save(auditLog);

        log.info("Companies import completed by admin {}: created={}, updated={}, errors={}",
                currentUser.getUserId(), created, updated, errors.size());

        String message = String.format("Import completed: %d created, %d updated", created, updated);
        if (!errors.isEmpty()) {
            message += "; " + errors.size() + " errors occurred";
        }
        return ApiResponse.success(null, message);
    }

    private List<CompanyImportDto> parseCompaniesCsv(String fileData) {
        List<CompanyImportDto> companies = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new java.io.ByteArrayInputStream(fileData.getBytes())))) {

            CSVParser parser = CSVFormat.DEFAULT
                    .withFirstRecordAsHeader()
                    .withIgnoreHeaderCase()
                    .withTrim()
                    .parse(reader);

            for (CSVRecord record : parser) {
                String companyName = record.get("company_name");
                String slug = record.get("slug");
                String logoUrl = record.get("logo_url");

                if (companyName != null && !companyName.trim().isEmpty()) {
                    // Generate slug from company name if not provided
                    if (slug == null || slug.trim().isEmpty()) {
                        slug = companyName.toLowerCase()
                                .replaceAll("[^a-z0-9]+", "-")
                                .replaceAll("^-|-$", "");
                    }

                    companies.add(new CompanyImportDto(
                            companyName.trim(),
                            slug.trim(),
                            logoUrl != null ? logoUrl.trim() : null
                    ));
                }
            }
        } catch (IOException e) {
            log.error("Failed to parse companies CSV", e);
            throw new BusinessException("INVALID_CSV", "Failed to parse CSV data: " + e.getMessage());
        }

        return companies;
    }

    // Inner DTO for CSV parsing
    private static class CompanyImportDto {
        private final String companyName;
        private final String slug;
        private final String logoUrl;

        public CompanyImportDto(String companyName, String slug, String logoUrl) {
            this.companyName = companyName;
            this.slug = slug;
            this.logoUrl = logoUrl;
        }

        public String getCompanyName() { return companyName; }
        public String getSlug() { return slug; }
        public String getLogoUrl() { return logoUrl; }
    }
}