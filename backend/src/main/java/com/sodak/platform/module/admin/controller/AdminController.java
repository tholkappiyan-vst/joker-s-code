package com.sodak.platform.module.admin.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.module.admin.dto.AdminUserDto;
import com.sodak.platform.module.admin.service.AdminService;
import com.sodak.platform.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin-only user and company management endpoints")
@PreAuthorize("hasRole('ADMIN') or hasRole('SUPERADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    @Operation(summary = "List users with filters")
    public ResponseEntity<ApiResponse<PageResponse<AdminUserDto>>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean includeDeleted,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(adminService.listUsers(page, size, status, includeDeleted, currentUser));
    }

    @GetMapping("/users/pending")
    @Operation(summary = "List pending users awaiting approval")
    public ResponseEntity<ApiResponse<PageResponse<AdminUserDto>>> listPendingUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(adminService.listPendingUsers(page, size, currentUser));
    }

    @PostMapping("/users/{userId}/approve")
    @Operation(summary = "Approve a pending user")
    public ResponseEntity<ApiResponse<Void>> approveUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(adminService.approveUser(userId, currentUser));
    }

    @PostMapping("/users/{userId}/reject")
    @Operation(summary = "Reject a pending user")
    public ResponseEntity<ApiResponse<Void>> rejectUser(
            @PathVariable Long userId,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        String rejectionReason = request.get("rejectionReason");
        return ResponseEntity.ok(adminService.rejectUser(userId, rejectionReason, currentUser));
    }

    @PostMapping("/users/{userId}")
    @Operation(summary = "Assign role to user")
    public ResponseEntity<ApiResponse<Void>> assignRole(
            @PathVariable Long userId,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        String roleName = request.get("roleName");
        return ResponseEntity.ok(adminService.assignRole(userId, roleName, currentUser));
    }

    @DeleteMapping("/users/{userId}")
    @Operation(summary = "Disable/soft delete a user")
    public ResponseEntity<ApiResponse<Void>> disableUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(adminService.disableUser(userId, currentUser));
    }

    @PostMapping("/companies/import")
    @Operation(summary = "Import companies from Google Drive sheet")
    public ResponseEntity<ApiResponse<Void>> importCompanies(
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        String fileData = request.get("fileData");
        return ResponseEntity.ok(adminService.importCompanies(fileData, currentUser));
    }
}