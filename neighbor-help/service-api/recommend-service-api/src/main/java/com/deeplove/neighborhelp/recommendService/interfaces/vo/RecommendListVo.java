package com.deeplove.neighborhelp.recommendService.interfaces.vo;

import com.deeplove.neighborhelp.recommendService.domain.entity.Recommend;
import lombok.Data;

import java.util.List;

@Data
public class RecommendListVo {
    List<Recommend> recommendList;
}
