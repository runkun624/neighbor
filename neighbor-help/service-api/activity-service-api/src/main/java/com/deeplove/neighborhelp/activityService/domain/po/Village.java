package com.deeplove.neighborhelp.activityService.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * <p>
 * 社区/村
 * </p>
 *
 * @author 邹璞
 * @since 2025-04-15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("village")
@ApiModel(value="Village对象", description="社区/村")
public class Village implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "code", type = IdType.NONE)
    private String code;

    private String name;

    private Integer streetCode;

    private Integer provinceCode;

    private Integer cityCode;

    private Integer areaCode;


}
