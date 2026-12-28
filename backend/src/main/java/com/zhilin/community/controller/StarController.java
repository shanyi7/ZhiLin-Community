package com.zhilin.community.controller;

import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.request.StarRequest;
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
@RequestMapping("/star")
@RequiredArgsConstructor
public class StarController {
    private final LikeService likeService;

    @PostMapping("/toggle")
    public Result toggleStar(@CurrentUser AuthUser currentUser, @Valid @RequestBody StarRequest request) {
        likeService.toggleStar(currentUser.userId(), request.getPostId(), request.getAction());
        return Result.success();
    }
}
