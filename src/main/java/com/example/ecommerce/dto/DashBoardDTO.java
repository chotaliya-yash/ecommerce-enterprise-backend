package com.example.ecommerce.dto;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
@Builder
public class DashBoardDTO {
    private Long TotalProduct;
    private Long TotalOrder;
    private Long TotalShipping;
    private Long TotalEmployee;
    private Long TotalUser;
    private Long TotalIncome;
}
