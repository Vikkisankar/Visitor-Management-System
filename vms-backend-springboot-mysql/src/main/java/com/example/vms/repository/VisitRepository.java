package com.example.vms.repository;

import com.example.vms.entity.Visit;
import com.example.vms.enums.VisitStatus;
import com.example.vms.enums.VisitorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    // ✅ Counts for dashboard
    long countByStatus(VisitStatus status);

    @Query("SELECT v.visitingCompany.name, COUNT(v) FROM Visit v GROUP BY v.visitingCompany.name")
    List<Object[]> countByCompany();

    @Query("SELECT v.type, COUNT(v) FROM Visit v GROUP BY v.type")
    List<Object[]> countByType();

    // ✅ Report filters
    List<Visit> findByRequestedAtBetween(LocalDateTime from, LocalDateTime to);

    List<Visit> findByRequestedAtBetweenAndVisitingCompany_Id(LocalDateTime from, LocalDateTime to, Long companyId);

    List<Visit> findByRequestedAtBetweenAndType(LocalDateTime from, LocalDateTime to, VisitorType type);

    List<Visit> findByRequestedAtBetweenAndVisitingCompany_IdAndType(LocalDateTime from, LocalDateTime to, Long companyId, VisitorType type);
}
