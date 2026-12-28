package com.zhilin.community.controller;

import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.request.LikeRequest;
import com.zhilin.community.pojo.response.LikeResponse;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.LikeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/like")
@RequiredArgsConstructor
public class LikeController {
    private final LikeService likeService;

    @PostMapping("/toggle")
    public Result toggleLike(@CurrentUser AuthUser currentUser, @Valid @RequestBody LikeRequest request) {
        LikeResponse response = likeService.toggleLike(
                currentUser.userId(),
                request.getTargetType(),
                request.getTargetId(),
                request.getAction()
        );
        return Result.success(response);
    }
}
