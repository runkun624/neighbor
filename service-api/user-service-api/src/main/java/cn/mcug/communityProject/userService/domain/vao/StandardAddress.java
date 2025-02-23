package cn.mcug.communityProject.userService.domain.vao;

import lombok.Data;

@Data
public class StandardAddress {
    private String addressName;
    private String address;
    private long latitude;
    private long longitude;
}
