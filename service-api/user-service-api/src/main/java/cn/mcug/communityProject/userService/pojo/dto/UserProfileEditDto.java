package cn.mcug.communityProject.userService.pojo.dto;

import cn.mcug.communityProject.userService.pojo.type.AddressRole;
import cn.mcug.communityProject.userService.pojo.type.ContactRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileEditDto {
    private Long userId;

    private String sex;
    private String avatar;

    private List<Long> deletedAddresses;
    private List<AddressDto> addresses;

    private List<Long> deletedContacts;
    private List<UserContactDto> contacts;

    @Data
    static class AddressDto {
        private String userAddress;
        private String addressName;
        private String address;
        private long latitude;
        private long longitude;
        private AddressRole urole;
    }

    @Data
    static class UserContactDto {
        private String contactName;
        private String contactPhone;
        private ContactRole contactRole;
    }
}
