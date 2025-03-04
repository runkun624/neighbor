package cn.mcug.communityProject.utils;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;

public class IdGeneratorUtil {
    public static long snowFlakeId(){
        return IdWorker.getId();
    }
}
