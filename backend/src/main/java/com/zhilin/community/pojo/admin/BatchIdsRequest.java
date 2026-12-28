package com.zhilin.community.pojo.admin;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BatchIdsRequest {
    @NotEmpty(message = "请至少选择一条记录")
    private List<Integer> ids;
}
