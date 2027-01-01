package com.zhilin.community.controller;

import com.github.pagehelper.PageInfo;
import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.request.CreateTopicRequest;
import com.zhilin.community.pojo.response.PostResponse;
import com.zhilin.community.pojo.response.TopicVO;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.TopicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/topics")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;

    @GetMapping("/hot")
    public Result getHotTopics(@RequestParam(defaultValue = "8") Integer limit) {
        List<TopicVO> topics = topicService.getHotTopics(limit);
        return Result.success(topics);
    }

    @GetMapping
    public Result getTopics(@RequestParam(required = false) String keyword,
                            @RequestParam(defaultValue = "1") Integer pageNum,
                            @RequestParam(defaultValue = "20") Integer pageSize) {
        PageInfo<TopicVO> pageInfo = topicService.getTopics(keyword, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    @GetMapping("/{topicId}")
    public Result getTopicDetail(@PathVariable Integer topicId) {
        TopicVO topic = topicService.getTopicDetail(topicId, true);
        return topic != null ? Result.success(topic) : Result.error("话题不存在");
    }

    @GetMapping("/{topicId}/posts")
    public Result getTopicPosts(@CurrentUser(required = false) AuthUser currentUser,
                                @PathVariable Integer topicId,
                                @RequestParam(defaultValue = "hot") String sort,
                                @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer pageSize) {
        Integer viewerId = currentUser != null ? currentUser.userId() : null;
        PageInfo<PostResponse> pageInfo = topicService.getTopicPosts(topicId, viewerId, sort, page, pageSize);
        return Result.success(pageInfo);
    }

    @PostMapping
    public Result createTopic(@CurrentUser AuthUser currentUser,
                              @Valid @RequestBody CreateTopicRequest request) {
        TopicVO created = topicService.findOrCreateTopic(
                request.getName(),
                request.getDescription(),
                currentUser.userId()
        );
        return Result.success(created);
    }
}
