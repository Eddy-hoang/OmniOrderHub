package com.intern.omniorderhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequest {
    @NotBlank(message = "Tên khách hàng không được để trống")
    private String name;

    @NotBlank(message = "Số điện thoại khách không được để trống")
    @Size(min =10,max = 11,message = "Số điện thoại phải có từ 10-11 chứ số")
    private String phone;

    private String email;
    private String address;
}
//DTO này nhận dữ liệu từ client khi tạo hoặc cập nhật khách hàng. Sử dụng validation để đảm bảo dữ liệu đầu vào hợp lệ.
