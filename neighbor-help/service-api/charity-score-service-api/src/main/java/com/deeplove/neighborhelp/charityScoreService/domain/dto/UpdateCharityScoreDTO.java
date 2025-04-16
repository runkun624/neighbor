package com.deeplove.neighborhelp.charityScoreService.domain.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateCharityScoreDTO {

    private Long orderId;
    private Integer score;
    private Long fromUserId;
    private Long toUserId;
}
