package com.deeplove.neighborhelp.userService.interfaces.dto;

import lombok.Getter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
public class VerifyVolunteerDto {
    private List<MultipartFile> pictures;
}
