package com.ra.base_spring_boot.repository.review;

import com.ra.base_spring_boot.model.entity.BusReview;
import com.ra.base_spring_boot.model.enums.BusReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BusReviewRepo extends JpaRepository<BusReview, Integer> {

    @Query("""
        select br
        from BusReview br
        where br.bus.id = :busId
          and br.status = :status
          and (:rating is null or br.rating = :rating)
        """)
    Page<BusReview> findByBusWithFilter(
            @Param("busId") Integer busId,
            @Param("status") BusReviewStatus status,
            @Param("rating") Integer rating,
            Pageable pageable
    );

    // kiểm tra đã review vé này chưa
    boolean existsByAccount_IdAndTicket_Id(Integer accountId, Integer ticketId);

    boolean existsByAccount_IdAndTicket_IdAndStatus(Integer accountId, Integer ticketId, BusReviewStatus status);

    Optional<BusReview> findByAccount_IdAndTicket_Id(Integer accountId, Integer ticketId);


    // lấy review để xóa
    Optional<BusReview> findByIdAndAccount_Id(Integer id, Integer accountId);
}
