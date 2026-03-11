package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.model.entity.BookingOrder;

import com.ra.base_spring_boot.model.enums.TicketStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface BookingOrderRepo extends JpaRepository<BookingOrder, Integer> {
    @Query("""
 select distinct oi.order from BookingOrderItem oi
  where oi.ticket.id in :ticketIds
""")
    List<BookingOrder> findOrdersByAnyTicketIds(Set<Integer> ticketIds);


    // Scope theo account (user); admin -> lấy tất cả ID
    @Query("select o.id from BookingOrder o where o.account.id = :accountId")
    List<Integer> findIdsByAccount(@Param("accountId") Integer accountId);

    @Query("select o.id from BookingOrder o")
    List<Integer> findAllIds();

    // Keyword theo station
    @Query("""
           select distinct o.id
           from BookingOrder o
             join o.items oi
             join oi.ticket t
             join t.schedule s
             join s.route r
             join r.departureStation ds
             join r.arrivalStation ars
           where lower(ds.name) like lower(concat('%', :keyword, '%'))
              or lower(ars.name) like lower(concat('%', :keyword, '%'))
              or lower(concat(ds.name, ' ', ars.name)) like lower(concat('%', :keyword, '%'))
           """)
    List<Integer> findIdsByKeyword(@Param("keyword") String keyword);

    // Lọc theo bus company id
    @Query("""
           select distinct o.id
           from BookingOrder o
             join o.items oi
             join oi.ticket t
             join t.schedule s
             join s.bus b
             join b.company c
           where c.id = :companyId
           """)
    List<Integer> findIdsByCompany(@Param("companyId") Integer companyId);

    // Lọc theo ticket status
    @Query("""
           select distinct o.id
           from BookingOrder o
             join o.items oi
             join oi.ticket t
           where t.status = :status
           """)
    List<Integer> findIdsByTicketStatus(@Param("status") TicketStatus status);

    // Phân trang trên TẬP ID
    @Query("""
           select o.id
           from BookingOrder o
           where o.id in :ids
           order by o.createdAt asc
           """)
    List<Integer> pageIdsAsc(@Param("ids") Collection<Integer> ids, Pageable pageable);

    @Query("""
           select o.id
           from BookingOrder o
           where o.id in :ids
           order by o.createdAt desc
           """)
    List<Integer> pageIdsDesc(@Param("ids") Collection<Integer> ids, Pageable pageable);

    @Query("select count(o) from BookingOrder o where o.id in :ids")
    long countByIdIn(@Param("ids") Collection<Integer> ids);

    // Nạp chi tiết bằng fetch join
    @Query("""
           select distinct o
           from BookingOrder o
             left join fetch o.items oi
             left join fetch oi.ticket t
             left join fetch t.seat seat
             left join fetch t.schedule s
             left join fetch s.route r
             left join fetch r.departureStation ds
             left join fetch r.arrivalStation ars
             left join fetch s.bus b
             left join fetch b.company c
           where o.id in :ids
           """)
    List<BookingOrder> fetchGraphByIds(@Param("ids") Collection<Integer> ids);
}