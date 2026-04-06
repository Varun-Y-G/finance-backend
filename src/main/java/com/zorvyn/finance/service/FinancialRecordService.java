package com.zorvyn.finance.service;

import com.zorvyn.finance.dto.RecordDto;
import com.zorvyn.finance.entity.FinancialRecord;
import com.zorvyn.finance.entity.User;
import com.zorvyn.finance.enums.TransactionType;
import com.zorvyn.finance.exception.ResourceNotFoundException;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import com.zorvyn.finance.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    public FinancialRecordService(FinancialRecordRepository recordRepository, UserRepository userRepository) {
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
    }

    public Page<RecordDto.Response> getRecords(TransactionType type, String category,
                                                LocalDate from, LocalDate to, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        return recordRepository.findAllFiltered(type, category, from, to, pageable)
                .map(RecordDto.Response::from);
    }

    public RecordDto.Response getRecordById(Long id) {
        return RecordDto.Response.from(findOrThrow(id));
    }

    public RecordDto.Response createRecord(RecordDto.CreateRequest request) {
        User currentUser = getCurrentUser();

        FinancialRecord record = new FinancialRecord();
        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory().trim());
        record.setDate(request.getDate());
        record.setNotes(request.getNotes());
        record.setCreatedBy(currentUser);
        record.setDeleted(false);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());

        return RecordDto.Response.from(recordRepository.save(record));
    }

    public RecordDto.Response updateRecord(Long id, RecordDto.UpdateRequest request) {
        FinancialRecord record = findOrThrow(id);

        if (request.getAmount() != null) record.setAmount(request.getAmount());
        if (request.getType() != null) record.setType(request.getType());
        if (request.getCategory() != null) record.setCategory(request.getCategory().trim());
        if (request.getDate() != null) record.setDate(request.getDate());
        if (request.getNotes() != null) record.setNotes(request.getNotes());
        record.setUpdatedAt(LocalDateTime.now());

        return RecordDto.Response.from(recordRepository.save(record));
    }

    public void deleteRecord(Long id) {
        FinancialRecord record = findOrThrow(id);
        record.setDeleted(true);
        record.setUpdatedAt(LocalDateTime.now());
        recordRepository.save(record);
    }

    private FinancialRecord findOrThrow(Long id) {
        return recordRepository.findById(id)
                .filter(r -> !r.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + id));
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }
}
