package com.zhilin.community.mapper;

import com.zhilin.community.pojo.database.Information;
import com.zhilin.community.pojo.database.User;
import com.zhilin.community.pojo.follows.FollowingData;
import com.zhilin.community.pojo.reset.ResetRequest;
import com.zhilin.community.pojo.user.UpdateForm;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.Instant;
import java.util.List;

@Mapper
public interface UserMapper {
    @Select("SELECT * FROM users WHERE chat_number = #{chatNumber} AND password_hash = #{passwordHash}")
    User checkUserByChatNumber(String chatNumber, String passwordHash);

    @Select("SELECT * FROM users JOIN information info ON users.user_id = info.user_id WHERE info.phone_number = #{phoneNumber} AND users.password_hash = #{passwordHash}")
    User checkUserByPhoneNumber(String phoneNumber, String passwordHash);

    @Select("SELECT * FROM users JOIN information info ON users.user_id = info.user_id WHERE info.email = #{email} AND users.password_hash = #{passwordHash}")
    User checkUserByEmail(String email, String passwordHash);

    @Select("SELECT * FROM users WHERE chat_number = #{chatNumber}")
    User findUserByChatNumber(String chatNumber);

    @Select("SELECT * FROM users JOIN information info ON users.user_id = info.user_id WHERE info.phone_number = #{phoneNumber}")
    User findUserByPhoneNumber(String phoneNumber);

    @Select("SELECT * FROM users JOIN information info ON users.user_id = info.user_id WHERE info.email = #{email}")
    User findUserByEmail(String email);

    Information getInformationByChatNumber(String chatNumber);

    void addUserInfo(User user);

    void addRelateInfo(Information information);

    boolean checkEmailExists(String email);

    @Select("SELECT EXISTS(SELECT 1 FROM information WHERE phone_number = #{phoneNumber})")
    boolean checkPhoneNumberExists(String phoneNumber);

    @Select("SELECT * FROM users WHERE chat_number = #{chatNumber}")
    User getUserByChatNumber(String chatNumber);

    @Select("SELECT * FROM users WHERE user_id = #{userId}")
    User getUserByID(int userId);

    @Update("UPDATE users SET password_hash = #{passwordHash} WHERE chat_number = #{chatNumber}")
    boolean updatePassword(ResetRequest resetRequest);

    @Select("SELECT * FROM information WHERE user_id = #{userId}")
    Information getInformationByUserId(int userId);

    @Select("SELECT COALESCE(MAX(user_id), 0) FROM users")
    int getLatestID();

    @Update("UPDATE information info JOIN users ON info.user_id = users.user_id SET avatar_url = #{avatarUrl} WHERE users.chat_number = #{chatNumber}")
    boolean updateAvatarUrl(String avatarUrl, String chatNumber);

    @Update("UPDATE information info JOIN users ON info.user_id = users.user_id SET cover_url = #{coverUrl} WHERE users.chat_number = #{chatNumber}")
    boolean updateCoverUrl(@Param("coverUrl") String coverUrl, @Param("chatNumber") String chatNumber);

    boolean updateInfo(UpdateForm updateForm);

    @Select("SELECT users.chat_number FROM users JOIN information info ON users.user_id = info.user_id WHERE info.email = #{email}")
    String getChatNumberByEmail(String email);

    @Update("UPDATE information info JOIN users ON users.user_id = users.user_id SET info.email = #{email} WHERE users.chat_number = #{chatNumber}")
    boolean updateEmail(String email, String chatNumber);

    @Update("UPDATE users SET last_login = #{lastLogin} WHERE chat_number = #{chatNumber}")
    void updateLastLogin(Instant lastLogin, String chatNumber);

    List<Information> selectAllInformation(String nickname, String gender, String community);

    @Select("SELECT * FROM users")
    List<User> selectAllUsers();

    @Update("UPDATE users SET password_hash = #{passwordHash} WHERE chat_number = #{chatNumber}")
    void updateUserPassword(String chatNumber, String passwordHash);

    List<User> selectAccountList(String chatNumber, String status, Instant startTime, Instant endTime);

    void updateAccountStatus(Integer userId, String status);

    void deleteAccountById(Integer userId);

    @Select("SELECT * FROM users WHERE chat_number = #{chatNumber} AND role = 'admin'")
    User checkAdminByChatNumber(String chatNumber);

    @Select("SELECT COALESCE(dm_policy, 'all') FROM information WHERE user_id = #{userId}")
    String getDmPolicyByUserId(@Param("userId") int userId);

    @Update("UPDATE information SET dm_policy = #{dmPolicy} WHERE user_id = #{userId}")
    boolean updateDmPolicy(@Param("userId") int userId, @Param("dmPolicy") String dmPolicy);

    List<FollowingData> searchUsers(@Param("keyword") String keyword,
                                    @Param("viewerId") int viewerId,
                                    @Param("limit") int limit);
}
