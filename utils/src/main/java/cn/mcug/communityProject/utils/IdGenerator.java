package cn.mcug.communityProject.utils;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;

public class IdGenerator {
    public static long snowFlakeId(){
        return IdWorker.getId();
    }
}
