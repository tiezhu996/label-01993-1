package com.toolbox.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.toolbox.entity.Tool;
import com.toolbox.entity.ToolCategory;
import com.toolbox.mapper.ToolCategoryMapper;
import com.toolbox.mapper.ToolMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ToolService {

    @Autowired
    private ToolCategoryMapper categoryMapper;

    @Autowired
    private ToolMapper toolMapper;

    public List<ToolCategory> getCategoriesWithTools() {
        List<ToolCategory> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<ToolCategory>()
                        .eq(ToolCategory::getStatus, 1)
                        .orderByAsc(ToolCategory::getSortOrder)
        );
        for (ToolCategory category : categories) {
            List<Tool> tools = toolMapper.selectList(
                    new LambdaQueryWrapper<Tool>()
                            .eq(Tool::getCategoryId, category.getId())
                            .eq(Tool::getStatus, 1)
                            .orderByAsc(Tool::getSortOrder)
            );
            category.setTools(tools);
        }
        return categories;
    }

    public List<ToolCategory> getCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<ToolCategory>()
                        .eq(ToolCategory::getStatus, 1)
                        .orderByAsc(ToolCategory::getSortOrder)
        );
    }
}
