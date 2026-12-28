package com.zhilin.community.controller;

import com.github.pagehelper.PageInfo;
import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.create.NewReplies;
import com.zhilin.community.pojo.response.RemarksResponse;
import com.zhilin.community.pojo.response.RepliesResponse;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.CommentsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentsController {
    private final CommentsService commentsService;

    @GetMapping("/all")
    public Result getAllRemarks(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String kind,
            @RequestParam(required = false) Integer postId,
            @RequestParam(required = false) String content
    ) {
        PageInfo<RemarksResponse> pageInfo = commentsService.getRemarksList(pageNum, pageSize, nickname, kind, postId, content);
        return Result.success(pageInfo);
    }

    @GetMapping("/replies")
    public Result getReplies(@CurrentUser(required = false) AuthUser currentUser,
                             @RequestParam Integer commentId,
                             @RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        Integer viewerId = currentUser != null ? currentUser.userId() : -1;
        PageInfo<RepliesResponse> pageInfo = commentsService.getRepliesList(viewerId, commentId, page, pageSize);
        return Result.success(pageInfo);
    }

    @PostMapping("/send-replies")
    public Result addReplies(@CurrentUser AuthUser currentUser, @Valid @RequestBody NewReplies reply) {
        // 防水平越权：回复者强制取自 JWT 身份
        reply.setUserId(currentUser.userId());
        commentsService.insertReplies(reply);
        return Result.success();
    }
}
