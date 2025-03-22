package cn.mcug.communityProject.ordermatch.service.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * @Author wangxinran1
 * @Date 2025/3/22 21:20
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkerMatchInput {
    private Set<Integer> skills;
    private long distance;
    private String geoHash;
}
