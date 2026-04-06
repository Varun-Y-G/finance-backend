package com.zorvyn.finance;

import com.zorvyn.finance.dto.RecordDto;
import com.zorvyn.finance.entity.FinancialRecord;
import com.zorvyn.finance.entity.User;
import com.zorvyn.finance.enums.Role;
import com.zorvyn.finance.enums.TransactionType;
import com.zorvyn.finance.exception.ResourceNotFoundException;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import com.zorvyn.finance.repository.UserRepository;
import com.zorvyn.finance.service.FinancialRecordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinancialRecordServiceTest {

    @Mock FinancialRecordRepository recordRepository;
    @Mock UserRepository userRepository;
    @InjectMocks FinancialRecordService recordService;

    private User adminUser;
    private FinancialRecord sampleRecord;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id(1L).username("admin").role(Role.ADMIN).active(true).build();

        sampleRecord = FinancialRecord.builder()
                .id(1L)
                .amount(new BigDecimal("500.00"))
                .type(TransactionType.INCOME)
                .category("Salary")
                .date(LocalDate.now())
                .deleted(false)
                .createdBy(adminUser)
                .build();

        // Mock security context
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin");
        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);
    }

    @Test
    void getRecordById_existingRecord_returnsDto() {
        when(recordRepository.findById(1L)).thenReturn(Optional.of(sampleRecord));
        RecordDto.Response result = recordService.getRecordById(1L);
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCategory()).isEqualTo("Salary");
    }

    @Test
    void getRecordById_deletedRecord_throwsNotFound() {
        sampleRecord.setDeleted(true);
        when(recordRepository.findById(1L)).thenReturn(Optional.of(sampleRecord));

        assertThatThrownBy(() -> recordService.getRecordById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createRecord_validRequest_savesAndReturns() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(recordRepository.save(any(FinancialRecord.class))).thenReturn(sampleRecord);

        RecordDto.CreateRequest req = new RecordDto.CreateRequest();
        req.setAmount(new BigDecimal("500.00"));
        req.setType(TransactionType.INCOME);
        req.setCategory("Salary");
        req.setDate(LocalDate.now());

        RecordDto.Response result = recordService.createRecord(req);
        assertThat(result.getType()).isEqualTo("INCOME");
        verify(recordRepository).save(any(FinancialRecord.class));
    }

    @Test
    void deleteRecord_softDeletesRecord() {
        when(recordRepository.findById(1L)).thenReturn(Optional.of(sampleRecord));
        when(recordRepository.save(any())).thenReturn(sampleRecord);

        recordService.deleteRecord(1L);

        assertThat(sampleRecord.isDeleted()).isTrue();
        verify(recordRepository).save(sampleRecord);
    }
}
