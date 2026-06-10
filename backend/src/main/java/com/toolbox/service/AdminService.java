package com.toolbox.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toolbox.common.BusinessException;
import com.toolbox.entity.ToolUsageLog;
import com.toolbox.entity.User;
import com.toolbox.mapper.ToolUsageLogMapper;
import com.toolbox.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AdminService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ToolUsageLogMapper logMapper;

    public Page<User> getUserList(int page, int size, String keyword) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        return userMapper.selectPage(pageParam, wrapper);
    }

    public void updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("User status updated: userId={}, status={}", userId, status);
    }

    public Page<ToolUsageLog> getUsageLogs(int page, int size, String toolCode) {
        Page<ToolUsageLog> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ToolUsageLog> wrapper = new LambdaQueryWrapper<>();
        if (toolCode != null && !toolCode.isEmpty()) {
            wrapper.eq(ToolUsageLog::getToolCode, toolCode);
        }
        wrapper.orderByDesc(ToolUsageLog::getCreatedAt);
        return logMapper.selectPage(pageParam, wrapper);
    }

    public Map<String, Object> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalUsers", userMapper.selectCount(null));
        dashboard.put("totalUsage", logMapper.selectCount(null));
        dashboard.put("toolStats", logMapper.selectToolUsageStats());
        dashboard.put("recentTrend", logMapper.selectRecentUsageTrend());
        return dashboard;
    }
}
