package com.ra.base_spring_boot.dto.req;

import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class StationDto {

    @NotBlank(message = "Tên bến xe không được để trống")
    @Size(max = 255, message = "Tên bến xe không được quá 255 ký tự")
    private String name;

    @NotBlank(message = "Ảnh không được để trống")
    @URL(message = "Ảnh phải là một URL hợp lệ")
    private String image;

    @NotBlank(message = "Ảnh nen không được để trống")
    @URL(message = "Ảnh nền phải là một URL hợp lệ") // xóa đi
    private String wallpaper;

    @Size(max = 500, message = "Mô tả không được quá 500 ký tự")
    private String descriptions;

    @NotBlank(message = "Địa điểm không được để trống")
    @Size(max = 255, message = "Địa điểm không được quá 255 ký tự")
    private String location;

    // sửa lại, ngày tạo là tự động ngày cập nhật cũng thế. dto không nhận các trường này

    @PastOrPresent(message = "Ngày tạo phải ở quá khứ hoặc hiện tại")
    private LocalDateTime createdAt;

    @PastOrPresent(message = "Ngày cập nhật phải ở quá khứ hoặc hiện tại")
    private LocalDateTime updatedAt;

}
