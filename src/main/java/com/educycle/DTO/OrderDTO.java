package com.educycle.DTO;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderDTO {
    private Integer goodsId;
    private String phone;
    private String dorm;
    private String remark;
    private BigDecimal amount;
    private Integer buyerId;
}