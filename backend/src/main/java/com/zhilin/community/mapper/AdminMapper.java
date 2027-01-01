package com.zhilin.community.mapper;

import com.zhilin.community.pojo.admin.AdminMessageVO;
import com.zhilin.community.pojo.admin.AdminUserInfoVO;
import com.zhilin.community.pojo.admin.AdminUserInfoUpdateRequest;
import com.zhilin.community.pojo.admin.UserAccountVO;
import com.zhilin.community.pojo.database.Declaration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Mapper
public interface AdminMapper {

    // ===== 账号管理 =====
    List<UserAccountVO> selectAccountVOList(@Param("chatNumber") String chatNumber,
                                            @Param("status") String status,
                                            @Param("role") String role,
                                            @Param("startTime") Instant startTime,
                                            @Param("endTime") Instant endTime);

    int updateUserStatus(@Param("userId") Integer userId, @Param("status") String status);

    int deleteOrphanLikesForUserContent(@Param("userId") Integer userId);

    int deleteUserNotifications(@Param("userId") Integer userId);

    int deleteUserLikes(@Param("userId") Integer userId);

    int deleteUserChatMessages(@Param("userId") Integer userId);

    int deleteUserChatSessions(@Param("userId") Integer userId);

    int deleteUserDeclarations(@Param("userId") Integer userId);

    int reassignUserTopics(@Param("userId") Integer userId, @Param("newCreatorId") Integer newCreatorId);

    int deleteUserInformation(@Param("userId") Integer userId);

    int deleteUserById(@Param("userId") Integer userId);

    // ===== 用户详细信息管理 =====
    List<AdminUserInfoVO> selectAdminUserInfoList(@Param("nickname") String nickname,
                                                  @Param("gender") String gender,
                                                  @Param("community") String community);

    int updateUserInfoByUserId(@Param("userId") Integer userId, @Param("req") AdminUserInfoUpdateRequest req);

    int countOtherUserByEmail(@Param("email") String email, @Param("excludeUserId") Integer excludeUserId);

    int countOtherUserByPhone(@Param("phone") String phone, @Param("excludeUserId") Integer excludeUserId);

    // ===== 公告管理 =====
    List<Declaration> selectDeclarations(@Param("title") String title, @Param("noticeType") String noticeType);

    int insertDeclaration(@Param("title") String title,
                          @Param("content") String content,
                          @Param("noticeType") String noticeType,
                          @Param("createTime") Instant createTime,
                          @Param("authorId") Integer authorId);

    Integer selectLastInsertId();

    int updateDeclaration(@Param("declareId") Integer declareId,
                          @Param("title") String title,
                          @Param("content") String content,
                          @Param("noticeType") String noticeType);

    int deleteDeclarationById(@Param("declareId") Integer declareId);

    int broadcastDeclarationNotifications(@Param("declareId") Integer declareId,
                                          @Param("authorId") Integer authorId,
                                          @Param("noticeType") String noticeType,
                                          @Param("content") String content,
                                          @Param("createTime") Instant createTime);

    int updateDeclarationNotifications(@Param("declareId") Integer declareId,
                                       @Param("noticeType") String noticeType,
                                       @Param("content") String content);

    int deleteDeclarationNotifications(@Param("declareId") Integer declareId);

    // ===== 帖子管理 =====
    int deletePostCascadeReplyLikes(@Param("postId") Integer postId);

    int deletePostCascadeReplyNotifications(@Param("postId") Integer postId);

    int deletePostCascadeCommentLikes(@Param("postId") Integer postId);

    int deletePostCascadeCommentNotifications(@Param("postId") Integer postId);

    int deletePostLikes(@Param("postId") Integer postId);

    int deletePostNotifications(@Param("postId") Integer postId);

    int deletePostById(@Param("postId") Integer postId);

    int syncTopicPostCounts();

    // ===== 评论与回复管理 =====
    Map<String, Object> selectCommentMeta(@Param("commentId") Integer commentId);

    int deleteCommentChildReplyLikes(@Param("commentId") Integer commentId);

    int deleteCommentChildReplyNotifications(@Param("commentId") Integer commentId);

    int deleteCommentLikes(@Param("commentId") Integer commentId);

    int deleteCommentNotifications(@Param("commentId") Integer commentId);

    int deleteCommentById(@Param("commentId") Integer commentId);

    Map<String, Object> selectReplyMeta(@Param("replyId") Integer replyId);

    int countDirectChildReplies(@Param("replyId") Integer replyId);

    int deleteReplyChildLikes(@Param("replyId") Integer replyId);

    int deleteReplyChildNotifications(@Param("replyId") Integer replyId);

    int deleteReplyLikes(@Param("replyId") Integer replyId);

    int deleteReplyNotifications(@Param("replyId") Integer replyId);

    int deleteReplyById(@Param("replyId") Integer replyId);

    int decrementPostComments(@Param("postId") Integer postId, @Param("delta") int delta);

    int decrementCommentReplies(@Param("commentId") Integer commentId, @Param("delta") int delta);

    // ===== 私信记录审计 =====
    List<AdminMessageVO> selectAdminMessages(@Param("keyword") String keyword,
                                             @Param("senderNickname") String senderNickname,
                                             @Param("messageType") String messageType,
                                             @Param("startTime") Instant startTime,
                                             @Param("endTime") Instant endTime);

    // ===== Dashboard 统计 =====
    long countUsers();

    long countTodayNewUsers();

    long countPosts();

    long countTodayNewPosts();

    long countCommentsAndReplies();

    long countMessages();

    long countDeclarations();

    List<Map<String, Object>> selectDailyUserCounts(@Param("days") int days);

    List<Map<String, Object>> selectDailyPostCounts(@Param("days") int days);

    List<Map<String, Object>> selectDailyCommentCounts(@Param("days") int days);

    List<Map<String, Object>> selectUserStatusDistribution();

    List<Map<String, Object>> selectTopAuthors(@Param("limit") int limit);

    List<Map<String, Object>> selectRecentPosts(@Param("limit") int limit);
}
