package cn.mcug.communityProject.ordermatchservice.service;

import cn.mcug.communityProject.ordermatch.service.api.model.CommunityOrderVo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface IOrderMatchService {
    List<CommunityOrderVo> getNearbyOrderList(int level, String centGeoHash);
}
