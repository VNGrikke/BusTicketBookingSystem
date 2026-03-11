package com.ra.base_spring_boot.dto.resp.page;

import com.ra.base_spring_boot.dto.resp.BannerResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaginationDTO {
    private int currentPage;
    private int pageSize;
    private int totalPages;
    private long totalItems;
    private List<BannerResponseDTO> content;
}
