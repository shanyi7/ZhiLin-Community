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

    public PageInfo<PostResponse> getAllPosts(Integer pageNum, Integer pageSize,
                                              String nickname, String content, Instant startTime, Instant endTime) {
        return getAllPosts(pageNum, pageSize, nickname, content, startTime, endTime, null);
    }

    public PageInfo<PostResponse> getAllPosts(Integer pageNum, Integer pageSize,
                                              String nickname, String content, Instant startTime, Instant endTime,
                                              Integer viewerId) {
        PageHelper.startPage(pageNum, pageSize);
        List<PostResponse> posts = postService.selectPostsList(nickname, content, startTime, endTime, viewerId);
        return new PageInfo<>(posts);
    }

    public PageInfo<PostResponse> getFollowedPosts(Integer userId, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<PostResponse> posts = postService.selectFollowedPosts(userId);
        return new PageInfo<>(posts);
    }

    public PageInfo<PostResponse> getHotPosts(Integer userId, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<PostResponse> posts = postService.selectHotPosts(userId);
        return new PageInfo<>(posts);
    }

    public PageInfo<PostResponse> getSelfPosts(Integer userId, Integer viewerId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<PostResponse> posts = postService.selectPostsListByUserId(userId, viewerId);
        return new PageInfo<>(posts);
    }

    public PageInfo<PostResponse> getCollectionsPosts(Integer userId, Integer viewerId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<PostResponse> posts = postService.selectCollectionsPostList(userId, viewerId);
        return new PageInfo<>(posts);
    }

    @Transactional
    public PostResponse createPost(String content, List<MultipartFile> images, Integer userId) throws IOException {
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

        Post post = new Post();
        post.setContent(content);
        post.setImages(imageUrls);
        post.setReleaseDate(Instant.now());
        post.setLikes(0);
        post.setComments(0);
        post.setStars(0);
        post.setUserId(userId);

        postService.createPost(post);
        return postService.selectPostById(post.getPostId(), userId);
    }
}
