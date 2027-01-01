package com.zhilin.community.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zhilin.community.exception.BusinessException;
import com.zhilin.community.mapper.TopicMapper;
import com.zhilin.community.pojo.database.Topic;
import com.zhilin.community.pojo.response.FriendLikerVO;
import com.zhilin.community.pojo.response.PostFriendLikeItem;
import com.zhilin.community.pojo.response.PostResponse;
import com.zhilin.community.pojo.response.PostTopicItem;
import com.zhilin.community.pojo.response.TopicVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class TopicService {

    private static final int MAX_FRIEND_LIKERS_PREVIEW = 2;
    private static final Pattern LEADING_HASHTAG_PATTERN = Pattern.compile("^\\s*#([^#\\r\\n]{2,24})#\\s*");

    private final TopicMapper topicMapper;

    public List<TopicVO> getHotTopics(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 30));
        return topicMapper.selectHotTopics(safeLimit);
    }

    public PageInfo<TopicVO> getTopics(String keyword, int pageNum, int pageSize) {
        int safePage = Math.max(1, pageNum);
        int safeSize = Math.max(1, Math.min(pageSize, 50));
        String trimmed = StringUtils.hasText(keyword) ? keyword.trim() : null;
        PageHelper.startPage(safePage, safeSize);
        return new PageInfo<>(topicMapper.selectTopics(trimmed));
    }

    @Transactional
    public TopicVO getTopicDetail(Integer topicId, boolean incrementView) {
        TopicVO existing = topicMapper.selectTopicById(topicId);
        if (existing == null) {
            return null;
        }
        if (incrementView) {
            topicMapper.incrementViewCount(topicId);
            existing.setViewCount((existing.getViewCount() == null ? 0 : existing.getViewCount()) + 1);
        }
        return existing;
    }

    @Transactional
    public TopicVO findOrCreateTopic(String rawName, String description, Integer creatorId) {
        String normalized = normalizeTopicName(rawName);
        if (normalized.length() < 2 || normalized.length() > 24) {
            throw new BusinessException("INVALID_TOPIC_NAME", "话题名称长度需在 2 到 24 个字符之间");
        }

        TopicVO existing = topicMapper.selectTopicByName(normalized);
        if (existing != null) {
            return existing;
        }

        Topic topic = new Topic();
        topic.setName(normalized);
        String desc = StringUtils.hasText(description)
                ? description.trim()
                : "围绕「#" + normalized + "」的日常分享与讨论，欢迎一起参与交流！";
        if (desc.length() > 250) {
            desc = desc.substring(0, 250);
        }
        topic.setDescription(desc);
        topic.setCreatorId(creatorId);
        topic.setPostCount(0);
        topic.setViewCount(1);
        topic.setIsOfficial(false);
        topic.setIsPinned(false);
        topic.setCreateTime(Instant.now());

        try {
            topicMapper.insertTopic(topic);
        } catch (DuplicateKeyException ignored) {
            // 并发同名创建时直接复用已存在的话题
        }
        return topicMapper.selectTopicByName(normalized);
    }

    @Transactional
    public TopicVO attachTopicToPost(Integer postId, Integer topicId, String topicName, Integer creatorId) {
        TopicVO resolved = null;
        if (topicId != null && topicId > 0) {
            resolved = topicMapper.selectTopicById(topicId);
        }
        if (resolved == null && StringUtils.hasText(topicName)) {
            resolved = findOrCreateTopic(topicName, null, creatorId);
        }
        if (resolved == null) {
            return null;
        }
        topicMapper.bindPostTopic(postId, resolved.getTopicId());
        topicMapper.recalculateTopicPostCount(resolved.getTopicId());
        return resolved;
    }

    public PageInfo<PostResponse> getTopicPosts(Integer topicId, Integer viewerId, String sort, int pageNum, int pageSize) {
        int safePage = Math.max(1, pageNum);
        int safeSize = Math.max(1, Math.min(pageSize, 50));
        String resolvedSort = "latest".equalsIgnoreCase(sort) ? "latest" : "hot";
        PageHelper.startPage(safePage, safeSize);
        List<PostResponse> posts = topicMapper.selectPostsByTopicId(topicId, viewerId, resolvedSort);
        PageInfo<PostResponse> pageInfo = new PageInfo<>(posts);
        enrichPosts(pageInfo.getList(), viewerId);
        return pageInfo;
    }

    public void enrichPost(PostResponse post, Integer viewerId) {
        if (post == null) {
            return;
        }
        enrichPosts(Collections.singletonList(post), viewerId);
    }

    /**
     * 批量为帖子列表装配主话题与好友点赞提醒（零 N+1 查询）
     */
    public void enrichPosts(List<PostResponse> posts, Integer viewerId) {
        if (posts == null || posts.isEmpty()) {
            return;
        }
        List<Integer> postIds = new ArrayList<>(posts.size());
        for (PostResponse post : posts) {
            if (post != null && post.getPostId() != null) {
                postIds.add(post.getPostId());
            }
        }
        if (postIds.isEmpty()) {
            return;
        }

        // 1) 批量装配主话题
        List<PostTopicItem> topicItems = topicMapper.selectTopicsByPostIds(postIds);
        Map<Integer, TopicVO> topicByPostId = new HashMap<>();
        if (topicItems != null) {
            for (PostTopicItem item : topicItems) {
                if (item.getPostId() != null && !topicByPostId.containsKey(item.getPostId())) {
                    TopicVO vo = new TopicVO();
                    vo.setTopicId(item.getTopicId());
                    vo.setName(item.getName());
                    vo.setIsOfficial(Boolean.TRUE.equals(item.getIsOfficial()));
                    vo.setIsPinned(Boolean.TRUE.equals(item.getIsPinned()));
                    topicByPostId.put(item.getPostId(), vo);
                }
            }
        }

        // 2) 批量装配好友点赞提醒（仅已登录态）
        Map<Integer, List<FriendLikerVO>> friendPreviewByPost = new HashMap<>();
        Map<Integer, Integer> friendCountByPost = new HashMap<>();
        if (viewerId != null && viewerId > 0) {
            List<PostFriendLikeItem> likeItems = topicMapper.selectFriendLikesByPostIds(viewerId, postIds);
            if (likeItems != null) {
                for (PostFriendLikeItem item : likeItems) {
                    Integer pid = item.getPostId();
                    if (pid == null) continue;
                    friendCountByPost.merge(pid, 1, Integer::sum);
                    List<FriendLikerVO> preview = friendPreviewByPost.computeIfAbsent(pid, k -> new ArrayList<>());
                    if (preview.size() < MAX_FRIEND_LIKERS_PREVIEW) {
                        preview.add(new FriendLikerVO(
                                item.getUserId(),
                                item.getChatNumber(),
                                item.getNickname(),
                                item.getAvatarUrl(),
                                Boolean.TRUE.equals(item.getIsMutual())
                        ));
                    }
                }
            }
        }

        for (PostResponse post : posts) {
            if (post == null || post.getPostId() == null) continue;
            Integer pid = post.getPostId();
            post.setTopic(topicByPostId.get(pid));
            post.setFriendLikers(friendPreviewByPost.getOrDefault(pid, Collections.emptyList()));
            post.setFriendLikeCount(friendCountByPost.getOrDefault(pid, 0));
        }
    }

    /**
     * 兼容用户在正文开头手打 `#话题名# ` 的发帖习惯：提取话题名并返回清理后的正文
     */
    public ExtractedTopic extractLeadingTopic(String content) {
        if (!StringUtils.hasText(content)) {
            return new ExtractedTopic(null, content == null ? "" : content);
        }
        Matcher matcher = LEADING_HASHTAG_PATTERN.matcher(content);
        if (matcher.find()) {
            String rawTag = normalizeTopicName(matcher.group(1));
            String stripped = content.substring(matcher.end()).trim();
            if (rawTag.length() >= 2 && rawTag.length() <= 24) {
                return new ExtractedTopic(rawTag, stripped.isEmpty() ? content.trim() : stripped);
            }
        }
        return new ExtractedTopic(null, content);
    }

    public String normalizeTopicName(String rawName) {
        if (rawName == null) return "";
        String cleaned = rawName.trim()
                .replace("#", "")
                .replaceAll("[\\r\\n\\t]+", " ")
                .replaceAll("\\s{2,}", " ")
                .trim();
        return cleaned;
    }

    public record ExtractedTopic(String topicName, String cleanedContent) {}
}
