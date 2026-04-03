package com.zorvyn.financedashboard.repository;

import com.zorvyn.financedashboard.entity.FinancialRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long>,
        JpaSpecificationExecutor<FinancialRecord> {

    Optional<FinancialRecord> findByIdAndDeletedFalse(Long id);

    List<FinancialRecord> findAllByDeletedFalse();

    @Query("""
            select fr from FinancialRecord fr
            where fr.deleted = false
            order by fr.date desc, fr.createdAt desc
            """)
    List<FinancialRecord> findRecentActive(Pageable pageable);

    @Query("""
            select count(fr) from FinancialRecord fr
            where fr.deleted = false
            """)
    long countActiveRecords();

    @Query("""
            select coalesce(sum(case when fr.type = com.zorvyn.financedashboard.enums.TransactionType.INCOME then fr.amount else 0 end), 0)
            from FinancialRecord fr
            where fr.deleted = false
            """)
    java.math.BigDecimal totalIncome();

    @Query("""
            select coalesce(sum(case when fr.type = com.zorvyn.financedashboard.enums.TransactionType.EXPENSE then fr.amount else 0 end), 0)
            from FinancialRecord fr
            where fr.deleted = false
            """)
    java.math.BigDecimal totalExpense();

    @Query("""
            select fr from FinancialRecord fr
            where fr.deleted = false and lower(fr.category) = lower(:category)
            """)
    List<FinancialRecord> findByCategoryIgnoreCaseActive(@Param("category") String category);
}
