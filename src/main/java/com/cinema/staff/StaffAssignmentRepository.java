package com.cinema.staff;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffAssignmentRepository extends JpaRepository<StaffAssignment, Long> {

    @EntityGraph(attributePaths = {"staff", "cinema"})
    Page<StaffAssignment> findByStaffId(Long staffId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"staff", "cinema"})
    Page<StaffAssignment> findAll(Pageable pageable);
}
