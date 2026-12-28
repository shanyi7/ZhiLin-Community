package com.zhilin.community.controller;

import com.zhilin.community.pojo.Result;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.UserService;
import com.zhilin.community.utils.AliOSSUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
public class UploadController {
    private final AliOSSUtils aliOSSUtils;
    private final UserService userService;

    @PutMapping("/user/update-avatar/{chatNumber}")
    public Result updateUserAvatar(@CurrentUser AuthUser currentUser,
                                   @RequestBody Map<String, String> request,
                                   @PathVariable String chatNumber) {
        if (!currentUser.isAdmin() && !currentUser.chatNumber().equals(chatNumber)) {
            return Result.error("无权修改其他用户头像");
        }
        String avatarUrl = request.get("avatarUrl");
        if (!StringUtils.hasText(avatarUrl)) {
            return Result.error("头像地址不能为空");
        }
        boolean res = userService.updateAvatarUrl(avatarUrl, chatNumber);
        log.info("社区用户：{}；执行头像更新操作--结果：{}", chatNumber, res ? "成功" : "失败");
        return res ? Result.success(avatarUrl) : Result.error("头像更新失败");
    }

    @PostMapping("/upload/image")
    public Result upload(MultipartFile image) throws IOException {
        String url = aliOSSUtils.upload(image);
        log.info("图片上传成功: {}", url);
        return Result.success(url);
    }
}
