package com.zhilin.community.pojo.admin;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DashboardStatsVO {
    private long totalUsers;
    private long todayNewUsers;
    private long totalPosts;
    private long todayNewPosts;
    private long totalComments;
    private long totalMessages;
    private long totalDeclarations;
    private long onlineUsers;

    private List<DailyTrendItem> dailyTrends;
    private List<Map<String, Object>> statusDistribution;
    private List<Map<String, Object>> topAuthors;
    private List<Map<String, Object>> recentPosts;

    @Data
    public static class DailyTrendItem {
        private String date;
        private long newUsers;
        private long newPosts;
        private long newComments;
    }
}
