package com.zorvyn.financedashboard.service;

import com.zorvyn.financedashboard.dto.request.CreateRecordRequest;
import com.zorvyn.financedashboard.dto.request.UpdateRecordRequest;
import com.zorvyn.financedashboard.dto.response.PagedResponse;
import com.zorvyn.financedashboard.dto.response.RecordResponse;
import com.zorvyn.financedashboard.entity.FinancialRecord;
import com.zorvyn.financedashboard.entity.User;
import com.zorvyn.financedashboard.enums.TransactionType;
import com.zorvyn.financedashboard.exception.ResourceNotFoundException;
import com.zorvyn.financedashboard.repository.FinancialRecordRepository;
import com.zorvyn.financedashboard.specification.FinancialRecordSpecification;
import com.zorvyn.financedashboard.util.MapperUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FinancialRecordService {

    private static final Logger logger = LoggerFactory.getLogger(FinancialRecordService.class);

    private final FinancialRecordRepository recordRepository;
    private final CurrentUserService currentUserService;

    public FinancialRecordService(FinancialRecordRepository recordRepository, CurrentUserService currentUserService) {
        this.recordRepository = recordRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public RecordResponse createRecord(CreateRecordRequest request) {
        User currentUser = currentUserService.getCurrentUser();
        FinancialRecord record = new FinancialRecord();
        applyRecordValues(record, request.amount(), request.type(), request.category(), request.date(), request.description());
        record.setCreatedBy(currentUser);
        FinancialRecord savedRecord = recordRepository.save(record);
        logger.info("Financial record created: id={}, by={}", savedRecord.getId(), currentUser.getUsername());
        return MapperUtil.toRecordResponse(savedRecord);
    }

    @Transactional(readOnly = true)
    public PagedResponse<RecordResponse> getRecords(
            TransactionType type,
            String category,
            LocalDate startDate,
            LocalDate endDate,
            String search,
            int page,
            int size,
            String sort
    ) {
        validatePagination(page, size);
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be before or equal to endDate");
        }
        Pageable pageable = PageRequest.of(page, size, parseSort(sort, "date", Sort.Direction.DESC));
        Page<RecordResponse> responsePage = recordRepository.findAll(
                FinancialRecordSpecification.filter(type, category, startDate, endDate, search),
                pageable
        ).map(MapperUtil::toRecordResponse);
        return PagedResponse.from(responsePage);
    }

    @Transactional(readOnly = true)
    public RecordResponse getRecord(Long id) {
        return MapperUtil.toRecordResponse(getActiveRecord(id));
    }

    @Transactional
    public RecordResponse updateRecord(Long id, UpdateRecordRequest request) {
        FinancialRecord record = getActiveRecord(id);
        applyRecordValues(record, request.amount(), request.type(), request.category(), request.date(), request.description());
        record.setUpdatedBy(currentUserService.getCurrentUser());
        FinancialRecord savedRecord = recordRepository.save(record);
        logger.info("Financial record updated: id={}, by={}", id, savedRecord.getUpdatedBy().getUsername());
        return MapperUtil.toRecordResponse(savedRecord);
    }

    @Transactional
    public void softDeleteRecord(Long id) {
        FinancialRecord record = getActiveRecord(id);
        record.setDeleted(true);
        record.setUpdatedBy(currentUserService.getCurrentUser());
        recordRepository.save(record);
        logger.info("Financial record soft-deleted: id={}", id);
    }

    private FinancialRecord getActiveRecord(Long id) {
        return recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record not found"));
    }

    private void applyRecordValues(
            FinancialRecord record,
            BigDecimal amount,
            TransactionType type,
            String category,
            LocalDate date,
            String description
    ) {
        record.setAmount(amount);
        record.setType(type);
        record.setCategory(category.trim());
        record.setDate(date);
        record.setDescription(description == null || description.isBlank() ? null : description.trim());
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page must be greater than or equal to 0");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Size must be between 1 and 100");
        }
    }

    private Sort parseSort(String sort, String defaultField, Sort.Direction defaultDirection) {
        String resolvedSort = (sort == null || sort.isBlank()) ? defaultField + "," + defaultDirection.name().toLowerCase() : sort;
        String[] parts = resolvedSort.split(",");
        String property = parts[0].trim();
        Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        return Sort.by(direction, property);
    }
}
