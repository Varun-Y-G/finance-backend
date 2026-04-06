package com.zorvyn.finance.controller;

import com.zorvyn.finance.dto.ApiResponse;
import com.zorvyn.finance.dto.RecordDto;
import com.zorvyn.finance.enums.TransactionType;
import com.zorvyn.finance.service.FinancialRecordService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/records")
public class FinancialRecordController {

    private final FinancialRecordService recordService;

    public FinancialRecordController(FinancialRecordService recordService) {
        this.recordService = recordService;
    }

    /**
     * GET /api/records
     * Query params: type, category, from (yyyy-MM-dd), to (yyyy-MM-dd), page, size
     * Access: VIEWER, ANALYST, ADMIN
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<RecordDto.Response>>> getRecords(
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Page<RecordDto.Response> records = recordService.getRecords(type, category, from, to, page, size);
        return ResponseEntity.ok(ApiResponse.success(records));
    }

    /**
     * GET /api/records/{id}
     * Access: VIEWER, ANALYST, ADMIN
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecordDto.Response>> getRecord(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(recordService.getRecordById(id)));
    }

    /**
     * POST /api/records
     * Access: ADMIN only (enforced by SecurityConfig)
     */
    @PostMapping
    public ResponseEntity<ApiResponse<RecordDto.Response>> createRecord(
            @Valid @RequestBody RecordDto.CreateRequest request) {
        RecordDto.Response created = recordService.createRecord(request);
        return ResponseEntity.status(201).body(ApiResponse.success("Record created", created));
    }

    /**
     * PUT /api/records/{id}
     * Access: ADMIN only
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RecordDto.Response>> updateRecord(
            @PathVariable Long id,
            @RequestBody RecordDto.UpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Record updated", recordService.updateRecord(id, request)));
    }

    /**
     * DELETE /api/records/{id}
     * Access: ADMIN only (soft delete)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRecord(@PathVariable Long id) {
        recordService.deleteRecord(id);
        return ResponseEntity.ok(ApiResponse.success("Record deleted", null));
    }
}
