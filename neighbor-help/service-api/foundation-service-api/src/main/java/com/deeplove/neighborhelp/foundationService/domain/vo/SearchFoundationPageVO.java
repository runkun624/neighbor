package com.deeplove.neighborhelp.foundationService.domain.vo;

import com.deeplove.neighborhelp.foundationService.domain.entity.FoundationArticle;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SearchFoundationPageVO {
    private long total; //总记录数

    private List<FoundationArticle> list; //当前页数据集合
}
