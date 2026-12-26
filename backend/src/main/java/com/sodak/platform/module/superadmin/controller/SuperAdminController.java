package com.sodak.platform.module.superadmin.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.module.superadmin.dto.AuditLogDto;
import com.sodak.platform.module.superadmin.dto.CollegePerformanceExportDto;
import com.sodak.platform.module.superadmin.dto.SuperAdminUserDto;
import com.sodak.platform.module.superadmin.service.SuperAdminService;
import com.sodak.platform.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/superadmin")
@RequiredArgsConstructor
@Tag(name = "SuperAdmin", description = "SuperAdmin-only platform management endpoints")
@PreAuthorize("hasRole('SUPERADMIN')")
public class SuperAdminController {

    private final SuperAdminService superAdminService;

    // Admin management
    @PostMapping("/admins/{userId}")
    @Operation(summary = "Assign ADMIN role to user")
    public ResponseEntity<ApiResponse<Void>> assignAdmin(
            @PathVariable Long userId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(superAdminService.assignAdmin(userId, currentUser));
    }

    @DeleteMapping("/admins/{userId}")
    @Operation(summary = "Revoke ADMIN role from user")
    public ResponseEntity<ApiResponse<Void>> revokeAdmin(
            @PathVariable Long userId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(superAdminService.revokeAdmin(userId, currentUser));
    }

    @PostMapping("/authors/{userId}")
    @Operation(summary = "Assign AUTHOR role to user")
    public ResponseEntity<ApiResponse<Void>> assignAuthor(
            @PathVariable Long userId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(superAdminService.assignAuthor(userId, currentUser));
    }

    @DeleteMapping("/authors/{userId}")
    @Operation(summary = "Revoke AUTHOR role from user")
    public ResponseEntity<ApiResponse<Void>> revokeAuthor(
            @PathVariable Long userId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(superAdminService.revokeAuthor(userId, currentUser));
    }

    @GetMapping("/admins")
    @Operation(summary = "List all admins")
    public ResponseEntity<ApiResponse<PageResponse<SuperAdminUserDto>>> listAdmins(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(superAdminService.listAdmins(page, size, currentUser));
    }

    @GetMapping("/admins/{adminId}/users")
    @Operation(summary = "List users assigned to an admin")
    public ResponseEntity<ApiResponse<PageResponse<SuperAdminUserDto>>> getAdminUsers(
            @PathVariable Long adminId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(superAdminService.getAdminUsers(adminId, page, size, currentUser));
    }

    @GetMapping("/authors")
    @Operation(summary = "List all authors")
    public ResponseEntity<ApiResponse<PageResponse<SuperAdminUserDto>>> listAuthors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(superAdminService.listAuthors(page, size, currentUser));
    }

    @GetMapping("/authors/{authorId}/problems")
    @Operation(summary = "List problems by author")
    public ResponseEntity<ApiResponse<PageResponse<SuperAdminUserDto>>> getAuthorProblems(
            @PathVariable Long authorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        // TODO: Implement
        return ResponseEntity.ok(ApiResponse.success(PageResponse.empty()));
    }

    @GetMapping("/authors/{authorId}/tracks")
    @Operation(summary = "List tracks by author")
    public ResponseEntity<ApiResponse<PageResponse<SuperAdminUserDto>>> getAuthorTracks(
            @PathVariable Long authorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        // TODO: Implement
        return ResponseEntity.ok(ApiResponse.success(PageResponse.empty()));
    }

    @GetMapping("/colleges/{collegeId}/performance/export")
    @Operation(summary = "Export college performance as Excel")
    public ResponseEntity<Resource> exportCollegePerformance(
            @PathVariable Long collegeId,
            @AuthenticationPrincipal JwtUserDetails currentUser,
            HttpServletResponse response) {
        ApiResponse<Resource> result = superAdminService.exportCollegePerformance(collegeId, currentUser);
        Resource resource = result.getData();

        if (resource != null) {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=college-performance-" + collegeId + ".csv")
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .body(resource);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "Get audit logs with filters")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogDto>>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String targetType,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(superAdminService.getAuditLogs(page, size, action, targetType, currentUser));
    }
}