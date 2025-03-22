package cn.mcug.communityProject.userService.domain.entity;

import cn.mcug.communityProject.common.core.type.AddressRole;
import cn.mcug.communityProject.userService.domain.vao.StandardAddress;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAddress {
    @TableId
    Long addressId;
    Long userId;
    String userAddress;
    StandardAddress standardAddress;
    AddressRole urole;

    public UserAddress(Long addressId,
                       Long userId,
                       String userAddress,
                       String addressName,
                       String address,
                       long latitude,
                       long longitude,
                       String urole) {
        this.addressId = addressId;
        this.userId = userId;
        this.userAddress = userAddress;
        this.standardAddress = new StandardAddress(addressName, address, latitude, longitude);
        this.urole = AddressRole.valueOf(urole);
    }
}
