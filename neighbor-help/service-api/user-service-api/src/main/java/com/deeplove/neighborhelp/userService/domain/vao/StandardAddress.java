package com.deeplove.neighborhelp.userService.domain.vao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StandardAddress {
    private String addressName;
    private String address;
    private long latitude;
    private long longitude;
}
