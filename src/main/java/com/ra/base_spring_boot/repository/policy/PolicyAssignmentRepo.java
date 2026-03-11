package com.ra.base_spring_boot.repository.policy;

import com.ra.base_spring_boot.model.entity.PolicyAssignment;
import com.ra.base_spring_boot.model.enums.PolicyScope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PolicyAssignmentRepo extends JpaRepository<PolicyAssignment, Integer> {
    @Query("""
        select pa from PolicyAssignment pa
         where pa.scope = :scope
           and ((:targetId is null and pa.targetId is null) or pa.targetId = :targetId)
           and pa.active = true
         order by pa.id desc
    """)
    Optional<PolicyAssignment> findActiveAssignment(PolicyScope scope, Integer targetId);
}
