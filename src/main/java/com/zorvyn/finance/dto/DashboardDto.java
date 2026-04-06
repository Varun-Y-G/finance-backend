package com.zorvyn.finance.dto;

import java.math.BigDecimal;
import java.util.List;

public class DashboardDto {

    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netBalance;
    private List<CategorySummary> categoryBreakdown;
    private List<MonthlyTrend> monthlyTrends;
    private List<RecordDto.Response> recentActivity;

    public DashboardDto() {}

    public BigDecimal getTotalIncome() { return totalIncome; }
    public void setTotalIncome(BigDecimal totalIncome) { this.totalIncome = totalIncome; }

    public BigDecimal getTotalExpenses() { return totalExpenses; }
    public void setTotalExpenses(BigDecimal totalExpenses) { this.totalExpenses = totalExpenses; }

    public BigDecimal getNetBalance() { return netBalance; }
    public void setNetBalance(BigDecimal netBalance) { this.netBalance = netBalance; }

    public List<CategorySummary> getCategoryBreakdown() { return categoryBreakdown; }
    public void setCategoryBreakdown(List<CategorySummary> categoryBreakdown) { this.categoryBreakdown = categoryBreakdown; }

    public List<MonthlyTrend> getMonthlyTrends() { return monthlyTrends; }
    public void setMonthlyTrends(List<MonthlyTrend> monthlyTrends) { this.monthlyTrends = monthlyTrends; }

    public List<RecordDto.Response> getRecentActivity() { return recentActivity; }
    public void setRecentActivity(List<RecordDto.Response> recentActivity) { this.recentActivity = recentActivity; }

    public static class CategorySummary {
        private String category;
        private String type;
        private BigDecimal total;

        public CategorySummary() {}
        public CategorySummary(String category, String type, BigDecimal total) {
            this.category = category;
            this.type = type;
            this.total = total;
        }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal total) { this.total = total; }
    }

    public static class MonthlyTrend {
        private String month;
        private String type;
        private BigDecimal total;

        public MonthlyTrend() {}
        public MonthlyTrend(String month, String type, BigDecimal total) {
            this.month = month;
            this.type = type;
            this.total = total;
        }

        public String getMonth() { return month; }
        public void setMonth(String month) { this.month = month; }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal total) { this.total = total; }
    }
}
