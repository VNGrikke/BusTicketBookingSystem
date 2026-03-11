package com.ra.base_spring_boot.dto.resp.page;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PagedResultDTO<T> {
    private List<T> items;
    private PaginationDTO pagination;
}
