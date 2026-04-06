package com.zorvyn.finance.service;

import com.zorvyn.finance.dto.DashboardDto;
import com.zorvyn.finance.dto.RecordDto;
import com.zorvyn.finance.enums.TransactionType;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final FinancialRecordRepository recordRepository;

    public DashboardService(FinancialRecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    public DashboardDto getSummary() {
        BigDecimal totalIncome = recordRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(TransactionType.EXPENSE);

        List<DashboardDto.CategorySummary> categoryBreakdown = recordRepository.categoryTotals()
                .stream()
                .map(row -> {
                    String category = (String) row[0];
                    // row[1] may be a TransactionType enum or a String depending on JPA
                    String type = row[1] instanceof TransactionType
                            ? ((TransactionType) row[1]).name()
                            : String.valueOf(row[1]);
                    BigDecimal total = new BigDecimal(row[2].toString());
                    return new DashboardDto.CategorySummary(category, type, total);
                })
                .collect(Collectors.toList());

        List<DashboardDto.MonthlyTrend> monthlyTrends = recordRepository.monthlyTrend()
                .stream()
                .map(row -> {
                    String month = String.valueOf(row[0]);
                    String type = String.valueOf(row[1]);
                    BigDecimal total = new BigDecimal(row[2].toString());
                    return new DashboardDto.MonthlyTrend(month, type, total);
                })
                .collect(Collectors.toList());

        List<RecordDto.Response> recentActivity = recordRepository
                .findRecentActivity(PageRequest.of(0, 10))
                .stream()
                .map(RecordDto.Response::from)
                .collect(Collectors.toList());

        DashboardDto dto = new DashboardDto();
        dto.setTotalIncome(totalIncome);
        dto.setTotalExpenses(totalExpenses);
        dto.setNetBalance(totalIncome.subtract(totalExpenses));
        dto.setCategoryBreakdown(categoryBreakdown);
        dto.setMonthlyTrends(monthlyTrends);
        dto.setRecentActivity(recentActivity);
        return dto;
    }
}
