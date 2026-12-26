package com.sodak.platform.module.superadmin.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.AuditLog;
import com.sodak.platform.domain.entity.College;
import com.sodak.platform.domain.entity.CollegeMembership;
import com.sodak.platform.domain.entity.Role;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.domain.repository.AuditLogRepository;
import com.sodak.platform.domain.repository.CollegeMembershipRepository;
import com.sodak.platform.domain.repository.CollegeRepository;
import com.sodak.platform.domain.repository.RoleRepository;
import com.sodak.platform.domain.repository.UserRepository;
import com.sodak.platform.module.superadmin.dto.AuditLogDto;
import com.sodak.platform.module.superadmin.dto.CollegePerformanceExportDto;
import com.sodak.platform.module.superadmin.dto.SuperAdminUserDto;
import com.sodak.platform.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SuperAdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuditLogRepository auditLogRepository;
    private final CollegeRepository collegeRepository;
    private final CollegeMembershipRepository collegeMembershipRepository;

    // Admin management
    @Transactional
    public ApiResponse<Void> assignAdmin(Long userId, JwtUserDetails currentUser) {
        return assignRoleInternal(userId, Role.RoleName.ADMIN, currentUser, "ASSIGN_ADMIN");
    }

    @Transactional
    public ApiResponse<Void> revokeAdmin(Long userId, JwtUserDetails currentUser) {
        return revokeRoleInternal(userId, Role.RoleName.ADMIN, currentUser, "REVOKE_ADMIN");
    }

    @Transactional
    public ApiResponse<Void> assignAuthor(Long userId, JwtUserDetails currentUser) {
        return assignRoleInternal(userId, Role.RoleName.AUTHOR, currentUser, "ASSIGN_AUTHOR");
    }

    @Transactional
    public ApiResponse<Void> revokeAuthor(Long userId, JwtUserDetails currentUser) {
        return revokeRoleInternal(userId, Role.RoleName.AUTHOR, currentUser, "REVOKE_AUTHOR");
    }

    private ApiResponse<Void> assignRoleInternal(Long userId, Role.RoleName roleName, JwtUserDetails currentUser, String auditAction) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));

        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new BusinessException("ROLE_NOT_FOUND", "Role not found: " + roleName));

        if (!user.getRoles().contains(role)) {
            user.getRoles().add(role);
            userRepository.save(user);

            AuditLog auditLog = AuditLog.builder()
                    .actor(currentUser.getUserId() != null ? User.builder().userId(currentUser.getUserId()).build() : null)
                    .action(auditAction)
                    .targetType("USER")
                    .targetId(userId.toString())
                    .details("{\"role\":\"" + roleName + "\",\"assignedBy\":" + currentUser.getUserId() + "}")
                    .build();
            auditLogRepository.save(auditLog);

            log.info("Role {} assigned to user {} by superadmin {}", roleName, userId, currentUser.getUserId());
        }

        return ApiResponse.success(null, "Role assigned successfully");
    }

    private ApiResponse<Void> revokeRoleInternal(Long userId, Role.RoleName roleName, JwtUserDetails currentUser, String auditAction) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));

        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new BusinessException("ROLE_NOT_FOUND", "Role not found: " + roleName));

        if (user.getRoles().contains(role)) {
            user.getRoles().remove(role);
            userRepository.save(user);

            AuditLog auditLog = AuditLog.builder()
                    .actor(currentUser.getUserId() != null ? User.builder().userId(currentUser.getUserId()).build() : null)
                    .action(auditAction)
                    .targetType("USER")
                    .targetId(userId.toString())
                    .details("{\"role\":\"" + roleName + "\",\"revokedBy\":" + currentUser.getUserId() + "}")
                    .build();
            auditLogRepository.save(auditLog);

            log.info("Role {} revoked from user {} by superadmin {}", roleName, userId, currentUser.getUserId());
        }

        return ApiResponse.success(null, "Role revoked successfully");
    }

    public ApiResponse<PageResponse<SuperAdminUserDto>> listAdmins(int page, int size, JwtUserDetails currentUser) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Role adminRole = roleRepository.findByRoleName(Role.RoleName.ADMIN)
                .orElseThrow(() -> new BusinessException("ROLE_NOT_FOUND", "Admin role not found"));

        Page<User> userPage = userRepository.findByRolesContaining(adminRole, pageable);
        PageResponse<SuperAdminUserDto> response = PageResponse.of(userPage.map(this::toSuperAdminUserDto));
        return ApiResponse.success(response);
    }

    public ApiResponse<PageResponse<SuperAdminUserDto>> listAuthors(int page, int size, JwtUserDetails currentUser) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Role authorRole = roleRepository.findByRoleName(Role.RoleName.AUTHOR)
                .orElseThrow(() -> new BusinessException("ROLE_NOT_FOUND", "Author role not found"));

        Page<User> userPage = userRepository.findByRolesContaining(authorRole, pageable);
        PageResponse<SuperAdminUserDto> response = PageResponse.of(userPage.map(this::toSuperAdminUserDto));
        return ApiResponse.success(response);
    }

    public ApiResponse<PageResponse<SuperAdminUserDto>> getAdminUsers(Long adminId, int page, int size, JwtUserDetails currentUser) {
        // Get users assigned to this admin via admin_user_assignments
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        // TODO: Implement admin-user assignment query
        PageResponse<SuperAdminUserDto> response = PageResponse.empty();
        return ApiResponse.success(response);
    }

    public ApiResponse<PageResponse<AuditLogDto>> getAuditLogs(int page, int size, String action, String targetType, JwtUserDetails currentUser) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<AuditLog> auditPage;
        if (action != null && targetType != null) {
            auditPage = auditLogRepository.findByActionAndTargetType(action, targetType, pageable);
        } else if (action != null) {
            auditPage = auditLogRepository.findByAction(action, pageable);
        } else if (targetType != null) {
            auditPage = auditLogRepository.findByTargetType(targetType, pageable);
        } else {
            auditPage = auditLogRepository.findAll(pageable);
        }

        PageResponse<AuditLogDto> response = PageResponse.of(auditPage.map(this::toAuditLogDto));
        return ApiResponse.success(response);
    }

    public ApiResponse<Resource> exportCollegePerformance(Long collegeId, JwtUserDetails currentUser) {
        College college = collegeRepository.findById(collegeId)
                .orElseThrow(() -> new BusinessException("COLLEGE_NOT_FOUND", "College not found"));

        List<CollegeMembership> memberships = collegeMembershipRepository.findByCollegeId(collegeId);

        // Build export data
        CollegePerformanceExportDto exportDto = CollegePerformanceExportDto.builder()
                .collegeId(college.getCollegeId())
                .collegeName(college.getCollegeName())
                .domain(college.getDomain())
                .exportedAt(Instant.now())
                .students(memberships.stream().map(this::toStudentPerformanceDto).collect(Collectors.toList()))
                .stats(buildCollegeStats(memberships))
                .build();

        // Generate Excel/CSV
        byte[] excelData = generateExcel(exportDto);

        // Audit log
        AuditLog auditLog = AuditLog.builder()
                .actor(currentUser.getUserId() != null ? User.builder().userId(currentUser.getUserId()).build() : null)
                .action("EXPORT_COLLEGE_PERFORMANCE")
                .targetType("COLLEGE")
                .targetId(collegeId.toString())
                .details("{\"collegeId\":" + collegeId + ",\"exportedBy\":" + currentUser.getUserId() + "}")
                .build();
        auditLogRepository.save(auditLog);

        Resource resource = new ByteArrayResource(excelData);
        return ApiResponse.success(resource);
    }

    private SuperAdminUserDto toSuperAdminUserDto(User user) {
        String roleName = user.getRoles().stream()
                .map(r -> r.getRoleName().name())
                .filter(r -> !r.equals("CANDIDATE"))
                .findFirst()
                .orElse("CANDIDATE");

        return SuperAdminUserDto.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .firstName(user.getCandidateProfile() != null ? user.getCandidateProfile().getFirstName() : null)
                .lastName(user.getCandidateProfile() != null ? user.getCandidateProfile().getLastName() : null)
                .roleName(roleName)
                .assignedAt(user.getCreatedAt())
                .collegeDomain(user.getCandidateProfile() != null && user.getCandidateProfile().getCity() != null
                        ? user.getCandidateProfile().getCity().getCountry().getCountryName() : null)
                .build();
    }

    private AuditLogDto toAuditLogDto(AuditLog auditLog) {
        return AuditLogDto.builder()
                .auditId(auditLog.getAuditId())
                .actorUserId(auditLog.getActor() != null ? auditLog.getActor().getUserId() : null)
                .actorEmail(auditLog.getActor() != null ? auditLog.getActor().getEmail() : null)
                .action(auditLog.getAction())
                .targetType(auditLog.getTargetType())
                .targetId(auditLog.getTargetId())
                .details(auditLog.getDetails())
                .createdAt(auditLog.getCreatedAt())
                .build();
    }

    private CollegePerformanceExportDto.StudentPerformanceDto toStudentPerformanceDto(CollegeMembership membership) {
        User user = membership.getUser();
        return CollegePerformanceExportDto.StudentPerformanceDto.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .firstName(user.getCandidateProfile() != null ? user.getCandidateProfile().getFirstName() : null)
                .lastName(user.getCandidateProfile() != null ? user.getCandidateProfile().getLastName() : null)
                .solvedProblems(0) // TODO: Query from mv_candidate_dashboard_stats
                .totalSubmissions(0)
                .contestsRegistered(0)
                .contestsCompleted(0)
                .tracksCompleted(0)
                .averageScore(0.0)
                .lastActiveAt(user.getUpdatedAt() != null ? user.getUpdatedAt().toString() : null)
                .build();
    }

    private CollegePerformanceExportDto.CollegeStatsDto buildCollegeStats(List<CollegeMembership> memberships) {
        return CollegePerformanceExportDto.CollegeStatsDto.builder()
                .totalStudents(memberships.size())
                .activeStudents((int) memberships.stream().filter(m -> m.getStatus().equals("ACTIVE")).count())
                .totalSolvedProblems(0)
                .totalSubmissions(0)
                .totalContestRegistrations(0)
                .totalTrackCompletions(0)
                .build();
    }

    private byte[] generateExcel(CollegePerformanceExportDto exportDto) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("College Performance");

            // Header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // Data style
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            // Title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(exportDto.getCollegeName() + " - Performance Export");
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 8));

            // Meta info row
            Row metaRow = sheet.createRow(1);
            Cell metaCell = metaRow.createCell(0);
            metaCell.setCellValue("Domain: " + exportDto.getDomain() + " | Exported: " +
                DateTimeFormatter.ISO_DATE_TIME.format(exportDto.getExportedAt()));
            CellStyle metaStyle = workbook.createCellStyle();
            Font metaFont = workbook.createFont();
            metaFont.setItalic(true);
            metaStyle.setFont(metaFont);
            metaCell.setCellStyle(metaStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(1, 1, 0, 8));

            // Summary stats row
            Row statsRow = sheet.createRow(2);
            String[] statsHeaders = {"Total Students", "Active Students", "Total Solved Problems", "Total Submissions", "Total Contest Registrations", "Total Track Completions"};
            Object[] statsValues = {
                exportDto.getStats().getTotalStudents(),
                exportDto.getStats().getActiveStudents(),
                exportDto.getStats().getTotalSolvedProblems(),
                exportDto.getStats().getTotalSubmissions(),
                exportDto.getStats().getTotalContestRegistrations(),
                exportDto.getStats().getTotalTrackCompletions()
            };
            for (int i = 0; i < statsHeaders.length; i++) {
                Cell cell = statsRow.createCell(i);
                cell.setCellValue(statsHeaders[i]);
                cell.setCellStyle(headerStyle);
            }
            Row statsValueRow = sheet.createRow(3);
            for (int i = 0; i < statsValues.length; i++) {
                Cell cell = statsValueRow.createCell(i);
                cell.setCellValue(statsValues[i].toString());
                cell.setCellStyle(dataStyle);
            }

            // Blank row
            sheet.createRow(4);

            // Student data headers
            Row headerRow = sheet.createRow(5);
            String[] columns = {"User ID", "Email", "First Name", "Last Name", "Solved Problems", "Total Submissions", "Contests Registered", "Contests Completed", "Tracks Completed", "Average Score", "Last Active"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Student data rows
            int rowNum = 6;
            for (CollegePerformanceExportDto.StudentPerformanceDto student : exportDto.getStudents()) {
                Row row = sheet.createRow(rowNum++);
                Object[] values = {
                    student.getUserId(),
                    student.getEmail(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getSolvedProblems(),
                    student.getTotalSubmissions(),
                    student.getContestsRegistered(),
                    student.getContestsCompleted(),
                    student.getTracksCompleted(),
                    student.getAverageScore(),
                    student.getLastActiveAt()
                };
                for (int i = 0; i < values.length; i++) {
                    Cell cell = row.createCell(i);
                    Object val = values[i];
                    if (val instanceof Number) {
                        cell.setCellValue(((Number) val).doubleValue());
                    } else {
                        cell.setCellValue(val != null ? val.toString() : "");
                    }
                    cell.setCellStyle(dataStyle);
                }
            }

            // Auto-size columns
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            log.error("Failed to generate Excel export", e);
            // Fallback to CSV
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                StringBuilder csv = new StringBuilder();
                csv.append("User ID,Email,First Name,Last Name,Solved Problems,Total Submissions,Contests Registered,Tracks Completed,Average Score\n");
                for (CollegePerformanceExportDto.StudentPerformanceDto student : exportDto.getStudents()) {
                    csv.append(student.getUserId()).append(",")
                            .append(student.getEmail()).append(",")
                            .append(student.getFirstName()).append(",")
                            .append(student.getLastName()).append(",")
                            .append(student.getSolvedProblems()).append(",")
                            .append(student.getTotalSubmissions()).append(",")
                            .append(student.getContestsRegistered()).append(",")
                            .append(student.getTracksCompleted()).append(",")
                            .append(student.getAverageScore()).append("\n");
                }
                return csv.toString().getBytes();
            } catch (IOException ex) {
                log.error("Failed to generate CSV fallback", ex);
                return new byte[0];
            }
        }
    }
}