package com.zhilin.community.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zhilin.community.exception.BusinessException;
import com.zhilin.community.pojo.database.Post;
import com.zhilin.community.pojo.response.PostResponse;
import com.zhilin.community.utils.AliOSSUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DynamicService {

    private final AliOSSUtils aliOSSUtils;
    private final PostService postService;
    private final TopicService topicService;

    public PageInfo<PostResponse> getAllPosts(Integer pageNum, Integer pageSize,
                                              String nickname, String content, Instant startTime, Instant endTime) {
        return getAllPosts(pageNum, pageSize, nickname, content, startTime, endTime, null);
    }

    public PageInfo<PostResponse> getAllPosts(Integer pageNum, Integer pageSize,
                                              String nickname, String content, Instant startTime, Instant endTime,
                                              Integer viewerId) {
        PageHelper.startPage(pageNum, pageSize);
        List<PostResponse> posts = postService.selectPostsList(nickname, content, startTime, endTime, viewerId);
        PageInfo<PostResponse> pageInfo = new PageInfo<>(posts);
        topicService.enrichPosts(pageInfo.getList(), viewerId);
        return pageInfo;
    }

    public PageInfo<PostResponse> getFollowedPosts(Integer userId, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<PostResponse> posts = postService.selectFollowedPosts(userId);
        PageInfo<PostResponse> pageInfo = new PageInfo<>(posts);
        topicService.enrichPosts(pageInfo.getList(), userId);
        return pageInfo;
    }

    public PageInfo<PostResponse> getHotPosts(Integer userId, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<PostResponse> posts = postService.selectHotPosts(userId);
        PageInfo<PostResponse> pageInfo = new PageInfo<>(posts);
        topicService.enrichPosts(pageInfo.getList(), userId);
        return pageInfo;
    }

    public PageInfo<PostResponse> getSelfPosts(Integer userId, Integer viewerId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<PostResponse> posts = postService.selectPostsListByUserId(userId, viewerId);
        PageInfo<PostResponse> pageInfo = new PageInfo<>(posts);
        topicService.enrichPosts(pageInfo.getList(), viewerId);
        return pageInfo;
    }

    public PageInfo<PostResponse> getCollectionsPosts(Integer userId, Integer viewerId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<PostResponse> posts = postService.selectCollectionsPostList(userId, viewerId);
        PageInfo<PostResponse> pageInfo = new PageInfo<>(posts);
        topicService.enrichPosts(pageInfo.getList(), viewerId);
        return pageInfo;
    }

    @Transactional
    public PostResponse createPost(String content, List<MultipartFile> images, Integer userId) throws IOException {
        return createPost(content, images, userId, null, null);
    }

    @Transactional
    public PostResponse createPost(String content, List<MultipartFile> images, Integer userId,
                                   Integer topicId, String topicName) throws IOException {
        List<String> imageUrls = new ArrayList<>();
        if (images != null && !images.isEmpty()) {
            long nonEmptyCount = images.stream().filter(img -> img != null && !img.isEmpty()).count();
            if (nonEmptyCount > 9) {
                throw new BusinessException("TOO_MANY_IMAGES", "单条动态最多上传 9 张图片");
            }
            for (MultipartFile image : images) {
                if (image != null && !image.isEmpty()) {
                    imageUrls.add(aliOSSUtils.upload(image));
                }
            }
        }

        String finalContent = content != null ? content : "";
        String resolvedTopicName = topicName;
        if ((topicId == null || topicId <= 0) && !StringUtils.hasText(resolvedTopicName)) {
            TopicService.ExtractedTopic extracted = topicService.extractLeadingTopic(finalContent);
            if (extracted.topicName() != null) {
                resolvedTopicName = extracted.topicName();
                finalContent = extracted.cleanedContent();
            }
        }

        Post post = new Post();
        post.setContent(finalContent);
        post.setImages(imageUrls);
        post.setReleaseDate(Instant.now());
        post.setLikes(0);
        post.setComments(0);
        post.setStars(0);
        post.setUserId(userId);

        postService.createPost(post);
        if ((topicId != null && topicId > 0) || StringUtils.hasText(resolvedTopicName)) {
            topicService.attachTopicToPost(post.getPostId(), topicId, resolvedTopicName, userId);
        }

        PostResponse response = postService.selectPostById(post.getPostId(), userId);
        topicService.enrichPost(response, userId);
        return response;
    }
}
