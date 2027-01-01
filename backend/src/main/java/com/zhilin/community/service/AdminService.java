package com.zhilin.community.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zhilin.community.exception.BusinessException;
import com.zhilin.community.mapper.AdminMapper;
import com.zhilin.community.mapper.UserMapper;
import com.zhilin.community.pojo.admin.*;
import com.zhilin.community.pojo.database.Declaration;
import com.zhilin.community.pojo.database.User;
import com.zhilin.community.security.TokenRevocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminMapper adminMapper;
    private final UserMapper userMapper;
    private final TokenRevocationService tokenRevocationService;
    private final RedisTemplate<String, Object> redisTemplate;

    public DashboardStatsVO getDashboardStats() {
        DashboardStatsVO vo = new DashboardStatsVO();
        vo.setTotalUsers(adminMapper.countUsers());
        vo.setTodayNewUsers(adminMapper.countTodayNewUsers());
        vo.setTotalPosts(adminMapper.countPosts());
        vo.setTodayNewPosts(adminMapper.countTodayNewPosts());
        vo.setTotalComments(adminMapper.countCommentsAndReplies());
        vo.setTotalMessages(adminMapper.countMessages());
        vo.setTotalDeclarations(adminMapper.countDeclarations());

        vo.setOnlineUsers(countOnlineUsersByScan());

        // 构造近7天完整日期序列
        Map<String, Long> userMap = toDayCountMap(adminMapper.selectDailyUserCounts(6));
        Map<String, Long> postMap = toDayCountMap(adminMapper.selectDailyPostCounts(6));
        Map<String, Long> commentMap = toDayCountMap(adminMapper.selectDailyCommentCounts(6));

        List<DashboardStatsVO.DailyTrendItem> trends = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            String day = today.minusDays(i).format(fmt);
            DashboardStatsVO.DailyTrendItem item = new DashboardStatsVO.DailyTrendItem();
            item.setDate(day);
            item.setNewUsers(userMap.getOrDefault(day, 0L));
            item.setNewPosts(postMap.getOrDefault(day, 0L));
            item.setNewComments(commentMap.getOrDefault(day, 0L));
            trends.add(item);
        }
        vo.setDailyTrends(trends);
        vo.setStatusDistribution(adminMapper.selectUserStatusDistribution());
        vo.setTopAuthors(adminMapper.selectTopAuthors(5));
        vo.setRecentPosts(adminMapper.selectRecentPosts(5));
        return vo;
    }

    private long countOnlineUsersByScan() {
        try {
            Long count = redisTemplate.execute((RedisCallback<Long>) connection -> {
                long total = 0L;
                ScanOptions options = ScanOptions.scanOptions().match("presence:user:*").count(200).build();
                try (Cursor<byte[]> cursor = connection.keyCommands().scan(options)) {
                    while (cursor.hasNext()) {
                        cursor.next();
                        total++;
                    }
                }
                return total;
            });
            return count != null ? count : 0L;
        } catch (Exception e) {
            log.warn("SCAN 统计在线人数失败: {}", e.getMessage());
            return 0L;
        }
    }

    private Map<String, Long> toDayCountMap(List<Map<String, Object>> rows) {
        Map<String, Long> map = new HashMap<>();
        if (rows == null) {
            return map;
        }
        for (Map<String, Object> row : rows) {
            Object day = row.get("day");
            Object cnt = row.get("cnt");
            if (day != null && cnt instanceof Number num) {
                map.put(day.toString(), num.longValue());
            }
        }
        return map;
    }

    public PageInfo<UserAccountVO> getAccounts(Integer pageNum, Integer pageSize,
                                               String chatNumber, String status, String role,
                                               Instant startTime, Instant endTime) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<>(adminMapper.selectAccountVOList(chatNumber, status, role, startTime, endTime));
    }

    @Transactional
    public void updateAccountStatus(Integer operatorId, Integer targetUserId, String status) {
        if (operatorId.equals(targetUserId)) {
            throw new BusinessException("FORBIDDEN_SELF", "不能修改当前登录管理员自身的状态");
        }
        User target = userMapper.getUserByID(targetUserId);
        if (target == null) {
            throw new BusinessException("NOT_FOUND", "目标用户不存在");
        }
        if ("admin".equals(target.getRole())) {
            throw new BusinessException("FORBIDDEN_ADMIN", "不允许冻结或封禁管理员账号");
        }
        adminMapper.updateUserStatus(targetUserId, status);
        if ("frozen".equals(status) || "banned".equals(status)) {
            tokenRevocationService.revokeAllUserTokens(targetUserId);
            redisTemplate.delete("presence:user:" + targetUserId);
        }
        log.info("管理员 {} 将用户 {} 状态修改为 {}", operatorId, targetUserId, status);
    }

    @Transactional
    public void deleteUserAccount(Integer operatorId, Integer targetUserId) {
        if (operatorId.equals(targetUserId)) {
            throw new BusinessException("FORBIDDEN_SELF", "不能删除当前登录管理员自身账号");
        }
        User target = userMapper.getUserByID(targetUserId);
        if (target == null) {
            throw new BusinessException("NOT_FOUND", "目标用户不存在");
        }
        if ("admin".equals(target.getRole())) {
            throw new BusinessException("FORBIDDEN_ADMIN", "不允许删除管理员账号");
        }
        // 清理该用户被删帖子/评论/回复关联的孤儿点赞与通知，并按外键依赖顺序清理关联数据
        adminMapper.deleteOrphanLikesForUserContent(targetUserId);
        adminMapper.deleteUserNotifications(targetUserId);
        adminMapper.deleteUserLikes(targetUserId);
        adminMapper.deleteUserChatMessages(targetUserId);
        adminMapper.deleteUserChatSessions(targetUserId);
        adminMapper.deleteUserDeclarations(targetUserId);
        adminMapper.reassignUserTopics(targetUserId, operatorId);
        adminMapper.deleteUserInformation(targetUserId);
        adminMapper.deleteUserById(targetUserId);
        adminMapper.syncTopicPostCounts();

        tokenRevocationService.revokeAllUserTokens(targetUserId);
        redisTemplate.delete("presence:user:" + targetUserId);
        log.info("管理员 {} 删除了用户账号 {}", operatorId, targetUserId);
    }

    public PageInfo<AdminUserInfoVO> getAdminUserInfoList(Integer pageNum, Integer pageSize,
                                                          String nickname, String gender, String community) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<>(adminMapper.selectAdminUserInfoList(nickname, gender, community));
    }

    @Transactional
    public void updateUserInfo(Integer targetUserId, AdminUserInfoUpdateRequest request) {
        User target = userMapper.getUserByID(targetUserId);
        if (target == null) {
            throw new BusinessException("NOT_FOUND", "目标用户不存在");
        }
        if (request.getGender() != null && request.getGender().isBlank()) {
            request.setGender(null);
        }
        if (StringUtils.hasText(request.getEmail())) {
            String email = request.getEmail().trim();
            request.setEmail(email);
            if (adminMapper.countOtherUserByEmail(email, targetUserId) > 0) {
                throw new BusinessException("DUPLICATE_EMAIL", "该邮箱已被其他用户占用");
            }
        }
        if (StringUtils.hasText(request.getPhoneNumber())) {
            String phone = request.getPhoneNumber().trim();
            request.setPhoneNumber(phone);
            if (adminMapper.countOtherUserByPhone(phone, targetUserId) > 0) {
                throw new BusinessException("DUPLICATE_PHONE", "该手机号已被其他用户占用");
            }
        }
        int updated = adminMapper.updateUserInfoByUserId(targetUserId, request);
        if (updated == 0) {
            throw new BusinessException("UPDATE_FAILED", "未找到该用户的资料记录");
        }
    }

    public PageInfo<Declaration> getDeclarations(Integer pageNum, Integer pageSize, String title, String noticeType) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<>(adminMapper.selectDeclarations(title, noticeType));
    }

    @Transactional
    public Integer createDeclaration(Integer adminId, DeclarationRequest request) {
        String noticeType = request.getNoticeType() != null ? request.getNoticeType() : "system";
        Instant now = Instant.now();
        adminMapper.insertDeclaration(request.getTitle().trim(), request.getContent().trim(), noticeType, now, adminId);
        Integer declareId = adminMapper.selectLastInsertId();
        if (declareId != null && declareId > 0) {
            adminMapper.broadcastDeclarationNotifications(declareId, adminId, noticeType, request.getContent().trim(), now);
        }
        log.info("管理员 {} 发布了系统公告 declareId={}", adminId, declareId);
        return declareId;
    }

    @Transactional
    public void updateDeclaration(Integer declareId, DeclarationRequest request) {
        String noticeType = request.getNoticeType() != null ? request.getNoticeType() : "system";
        int updated = adminMapper.updateDeclaration(declareId, request.getTitle().trim(), request.getContent().trim(), noticeType);
        if (updated == 0) {
            throw new BusinessException("NOT_FOUND", "公告不存在或已被删除");
        }
        adminMapper.updateDeclarationNotifications(declareId, noticeType, request.getContent().trim());
    }

    @Transactional
    public void deleteDeclaration(Integer declareId) {
        adminMapper.deleteDeclarationNotifications(declareId);
        int deleted = adminMapper.deleteDeclarationById(declareId);
        if (deleted == 0) {
            throw new BusinessException("NOT_FOUND", "公告不存在或已被删除");
        }
    }

    @Transactional
    public void deletePost(Integer postId) {
        // 先清理该帖子下所有评论与回复的点赞/通知，防止外键级联删除留下孤儿记录
        adminMapper.deletePostCascadeReplyLikes(postId);
        adminMapper.deletePostCascadeReplyNotifications(postId);
        adminMapper.deletePostCascadeCommentLikes(postId);
        adminMapper.deletePostCascadeCommentNotifications(postId);
        adminMapper.deletePostLikes(postId);
        adminMapper.deletePostNotifications(postId);
        int deleted = adminMapper.deletePostById(postId);
        if (deleted == 0) {
            throw new BusinessException("NOT_FOUND", "帖子不存在或已被删除");
        }
        adminMapper.syncTopicPostCounts();
    }

    @Transactional
    public int batchDeletePosts(List<Integer> postIds) {
        int count = 0;
        for (Integer postId : postIds) {
            adminMapper.deletePostCascadeReplyLikes(postId);
            adminMapper.deletePostCascadeReplyNotifications(postId);
            adminMapper.deletePostCascadeCommentLikes(postId);
            adminMapper.deletePostCascadeCommentNotifications(postId);
            adminMapper.deletePostLikes(postId);
            adminMapper.deletePostNotifications(postId);
            count += adminMapper.deletePostById(postId);
        }
        if (count > 0) {
            adminMapper.syncTopicPostCounts();
        }
        return count;
    }

    @Transactional
    public void deleteRemark(String kind, Integer originId) {
        if ("comment".equals(kind)) {
            Map<String, Object> meta = adminMapper.selectCommentMeta(originId);
            if (meta == null) {
                throw new BusinessException("NOT_FOUND", "评论不存在或已被删除");
            }
            Integer postId = ((Number) meta.get("postId")).intValue();
            int repliesCount = meta.get("repliesCount") instanceof Number n ? n.intValue() : 0;
            adminMapper.deleteCommentChildReplyLikes(originId);
            adminMapper.deleteCommentChildReplyNotifications(originId);
            adminMapper.deleteCommentLikes(originId);
            adminMapper.deleteCommentNotifications(originId);
            int deleted = adminMapper.deleteCommentById(originId);
            if (deleted > 0) {
                adminMapper.decrementPostComments(postId, 1 + repliesCount);
            }
        } else if ("reply".equals(kind)) {
            Map<String, Object> meta = adminMapper.selectReplyMeta(originId);
            if (meta == null) {
                throw new BusinessException("NOT_FOUND", "回复不存在或已被删除");
            }
            Integer postId = ((Number) meta.get("postId")).intValue();
            Integer parentCommentId = ((Number) meta.get("parentCommentId")).intValue();
            int childCount = adminMapper.countDirectChildReplies(originId);
            adminMapper.deleteReplyChildLikes(originId);
            adminMapper.deleteReplyChildNotifications(originId);
            adminMapper.deleteReplyLikes(originId);
            adminMapper.deleteReplyNotifications(originId);
            int deleted = adminMapper.deleteReplyById(originId);
            if (deleted > 0) {
                int totalRemoved = 1 + Math.max(0, childCount);
                adminMapper.decrementCommentReplies(parentCommentId, totalRemoved);
                adminMapper.decrementPostComments(postId, totalRemoved);
            }
        } else {
            throw new BusinessException("INVALID_KIND", "不支持的发言类型: " + kind);
        }
    }

    @Transactional
    public int batchDeleteRemarks(List<BatchRemarksDeleteRequest.RemarkItem> items) {
        int deleted = 0;
        for (BatchRemarksDeleteRequest.RemarkItem item : items) {
            try {
                deleteRemark(item.getKind(), item.getOriginId());
                deleted++;
            } catch (BusinessException ignored) {
                // 若回复随父评论级联删除，忽略已不存在项
            }
        }
        return deleted;
    }

    public PageInfo<AdminMessageVO> getAdminMessages(Integer pageNum, Integer pageSize,
                                                     String keyword, String senderNickname, String messageType,
                                                     Instant startTime, Instant endTime) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<>(adminMapper.selectAdminMessages(keyword, senderNickname, messageType, startTime, endTime));
    }
}
