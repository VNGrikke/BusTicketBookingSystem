package com.ra.base_spring_boot.dto.resp.page;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class PaginationResponse<T> {
    private List<T> items;
    private PaginationDTO pagination;
}
