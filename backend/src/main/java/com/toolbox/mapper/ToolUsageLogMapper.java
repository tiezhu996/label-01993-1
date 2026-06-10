package com.toolbox.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.toolbox.entity.ToolUsageLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ToolUsageLogMapper extends BaseMapper<ToolUsageLog> {

    @Select("SELECT tool_code, COUNT(*) as count FROM tool_usage_log GROUP BY tool_code ORDER BY count DESC LIMIT 10")
    List<Map<String, Object>> selectToolUsageStats();

    @Select("SELECT DATE(created_at) as date, COUNT(*) as count FROM tool_usage_log WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY) GROUP BY DATE(created_at) ORDER BY date")
    List<Map<String, Object>> selectRecentUsageTrend();
}
