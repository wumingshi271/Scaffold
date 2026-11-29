package com.personal.scaffold.modules.dto;

import com.personal.scaffold.common.constant.CommonConstant;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "用户分页查询参数")
public class UserPageQueryDTO {
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码不能小于1")
    @Schema(description = "页码")
    private Long pageNum = CommonConstant.DEFAULT_PAGE_NUM.longValue();

    @NotNull(message = "每页条数不能为空")
    @Min(value = 1, message = "每页条数不能小于1")
    @Max(value = 100, message = "每页条数不能超过100")
    @Schema(description = "每页条数")
    private Long pageSize = CommonConstant.DEFAULT_PAGE_SIZE.longValue();

    @Schema(description = "用户名，支持模糊查询")
    private String username;
}
