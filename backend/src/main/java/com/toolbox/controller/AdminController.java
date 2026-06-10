package com.toolbox.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toolbox.common.BusinessException;
import com.toolbox.common.Result;
import com.toolbox.entity.ToolUsageLog;
import com.toolbox.entity.User;
import com.toolbox.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    private void checkAdmin(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            throw new BusinessException(403, "Access denied: admin only");
        }
    }

    @GetMapping("/users")
    public Result<Page<User>> getUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(adminService.getUserList(page, size, keyword));
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body,
            HttpServletRequest request) {
        checkAdmin(request);
        adminService.updateUserStatus(id, body.get("status"));
        return Result.success();
    }

    @GetMapping("/logs")
    public Result<Page<ToolUsageLog>> getLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String toolCode,
            HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(adminService.getUsageLogs(page, size, toolCode));
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard(HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(adminService.getDashboard());
    }
}
