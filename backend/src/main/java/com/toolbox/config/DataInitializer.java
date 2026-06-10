package com.toolbox.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.toolbox.entity.Tool;
import com.toolbox.entity.User;
import com.toolbox.mapper.ToolMapper;
import com.toolbox.mapper.UserMapper;
import com.toolbox.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ToolMapper toolMapper;

    @Override
    public void run(String... args) {
        // Ensure admin user has correct password hash
        User admin = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, "admin")
        );
        if (admin != null) {
            String correctHash = AuthService.encryptPassword("admin123");
            if (!correctHash.equals(admin.getPassword())) {
                admin.setPassword(correctHash);
                userMapper.updateById(admin);
                log.info("Admin password hash corrected");
            }
        }

        User testUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, "testuser")
        );
        if (testUser != null) {
            String correctHash = AuthService.encryptPassword("user123");
            if (!correctHash.equals(testUser.getPassword())) {
                testUser.setPassword(correctHash);
                userMapper.updateById(testUser);
                log.info("Test user password hash corrected");
            }
        }

        // Ensure regex tool exists
        Tool regexTool = toolMapper.selectOne(
                new LambdaQueryWrapper<Tool>().eq(Tool::getCode, "REGEX")
        );
        if (regexTool == null) {
            Tool tool = new Tool();
            tool.setCategoryId(1L);
            tool.setName("正则表达式测试");
            tool.setCode("REGEX");
            tool.setDescription("输入正则表达式和测试文本，查看匹配结果与捕获分组高亮显示");
            tool.setIcon("el-icon-search");
            tool.setRoutePath("/tools/regex");
            tool.setSortOrder(5);
            tool.setStatus(1);
            toolMapper.insert(tool);
            log.info("Regex tool initialized");
        }
    }
}
