package com.zhilin.community.controller;

import com.github.pagehelper.PageInfo;
import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.create.NewComments;
import com.zhilin.community.pojo.response.CommentsResponse;
import com.zhilin.community.pojo.response.PostResponse;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.AdminService;
import com.zhilin.community.service.CommentsService;
import com.zhilin.community.service.DynamicService;
import com.zhilin.community.service.PostService;
import com.zhilin.community.service.TopicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Shanghai");

    private final PostService postService;
    private final DynamicService dynamicService;
    private final CommentsService commentsService;
    private final AdminService adminService;
    private final TopicService topicService;

    @GetMapping("/all")
    public Result getAllPosts(
            @CurrentUser(required = false) AuthUser currentUser,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        Instant startInstant = startDate != null ? startDate.atStartOfDay(APP_ZONE).toInstant() : null;
        Instant endInstant = endDate != null ? endDate.plusDays(1).atStartOfDay(APP_ZONE).toInstant() : null;
        Integer viewerId = currentUser != null ? currentUser.userId() : null;
        PageInfo<PostResponse> pageInfo = dynamicService.getAllPosts(pageNum, pageSize, nickname, content, startInstant, endInstant, viewerId);
        return Result.success(pageInfo);
    }

    @GetMapping("/followed")
    public Result getFollowedPosts(
            @CurrentUser AuthUser currentUser,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<PostResponse> pageInfo = dynamicService.getFollowedPosts(currentUser.userId(), page, pageSize);
        return Result.success(pageInfo);
    }

    @GetMapping("/hot")
    public Result getHotPosts(
            @CurrentUser(required = false) AuthUser currentUser,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Integer viewerId = currentUser != null ? currentUser.userId() : null;
        PageInfo<PostResponse> pageInfo = dynamicService.getHotPosts(viewerId, page, pageSize);
        return Result.success(pageInfo);
    }

    @GetMapping("/self")
    public Result getSelfPosts(
            @RequestParam(required = false) Integer userId,
            @CurrentUser AuthUser currentUser,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Integer targetUserId = userId != null ? userId : currentUser.userId();
        PageInfo<PostResponse> pageInfo = dynamicService.getSelfPosts(targetUserId, currentUser.userId(), pageNum, pageSize);
        return Result.success(pageInfo);
    }

    @GetMapping("/collections")
    public Result getCollectionsPosts(
            @RequestParam(required = false) Integer userId,
            @CurrentUser AuthUser currentUser,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Integer targetUserId = userId != null ? userId : currentUser.userId();
        PageInfo<PostResponse> pageInfo = dynamicService.getCollectionsPosts(targetUserId, currentUser.userId(), pageNum, pageSize);
        return Result.success(pageInfo);
    }

    @GetMapping("/{postId}")
    public Result getPost(@CurrentUser(required = false) AuthUser currentUser, @PathVariable Integer postId) {
        Integer viewerId = currentUser != null ? currentUser.userId() : null;
        PostResponse response = postService.selectPostById(postId, viewerId);
        if (response != null) {
            topicService.enrichPost(response, viewerId);
            return Result.success(response);
        }
        return Result.error("帖子不存在");
    }

    @PostMapping(value = {"/create", "/create/{userId}"}, consumes = "multipart/form-data")
    public Result createPost(@CurrentUser AuthUser currentUser,
                             @RequestParam("content") String content,
                             @RequestParam(value = "images", required = false) List<MultipartFile> images,
                             @RequestParam(value = "topicId", required = false) Integer topicId,
                             @RequestParam(value = "topicName", required = false) String topicName,
                             @PathVariable(value = "userId", required = false) Integer ignoredUserId) throws IOException {
        if (!StringUtils.hasText(content) && (images == null || images.isEmpty())) {
            return Result.error("帖子内容与图片不能同时为空");
        }
        if (content != null && content.length() > 5000) {
            return Result.error("帖子内容不能超过5000个字符");
        }
        // 防水平越权：发帖者强制取自 JWT 身份
        PostResponse response = dynamicService.createPost(
                content != null ? content : "",
                images,
                currentUser.userId(),
                topicId,
                topicName
        );
        return Result.success(response);
    }

    @GetMapping("/comments")
    public Result getComments(@CurrentUser(required = false) AuthUser currentUser,
                              @RequestParam Integer postId,
                              @RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer pageSize) {
        Integer viewerId = currentUser != null ? currentUser.userId() : -1;
        PageInfo<CommentsResponse> pageInfo = commentsService.getCommentsList(viewerId, postId, page, pageSize);
        return Result.success(pageInfo);
    }

    @PostMapping("/send-comments")
    public Result addComment(@CurrentUser AuthUser currentUser, @Valid @RequestBody NewComments newComments) {
        commentsService.insertComment(currentUser.userId(), newComments.getPostId(), newComments.getContent());
        return Result.success();
    }

    @DeleteMapping("/{postId}")
    public Result deleteOwnPost(@CurrentUser AuthUser currentUser, @PathVariable Integer postId) {
        PostResponse post = postService.selectPostById(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        if (!currentUser.isAdmin() && !currentUser.userId().equals(post.getUserId())) {
            return Result.error("无权删除他人的帖子");
        }
        adminService.deletePost(postId);
        return Result.success("帖子已删除");
    }
}
