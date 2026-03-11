package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.model.entity.BookingOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookingOrderItemRepo extends JpaRepository<BookingOrderItem, Integer> {
    List<BookingOrderItem> findByOrderId(Integer id);
}