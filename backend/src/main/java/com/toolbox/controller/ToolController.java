package com.toolbox.controller;

import com.toolbox.common.Result;
import com.toolbox.entity.ToolCategory;
import com.toolbox.service.ToolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tools")
public class ToolController {

    @Autowired
    private ToolService toolService;

    @GetMapping
    public Result<List<ToolCategory>> getToolsWithCategories() {
        return Result.success(toolService.getCategoriesWithTools());
    }

    @GetMapping("/categories")
    public Result<List<ToolCategory>> getCategories() {
        return Result.success(toolService.getCategories());
    }
}
