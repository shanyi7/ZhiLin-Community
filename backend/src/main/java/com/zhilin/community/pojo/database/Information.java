package com.zhilin.community.pojo.database;

import com.zhilin.community.pojo.session.NewSession;
import com.zhilin.community.pojo.user.Details;
import com.zhilin.community.pojo.user.Profile;
import com.zhilin.community.pojo.user.Stats;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class Information {
    private Integer infoId;
    private String nickname;
    private String avatarUrl;
    private String coverUrl;
    private String dmPolicy;
    private String gender;
    private String briefing;
    private Long following;
    private Long followers;
    private Long points;
    private Long likes;
    private Long views;
    private LocalDate birthday;
    private String phoneNumber;
    private String wechatId;
    private String email;
    private String district;
    private String community;
    private String address;
    private User userId;

    public Profile getProfile() {
        Profile profile = new Profile();
        if (userId != null) {
            profile.setUserId(userId.getUserId());
        }
        profile.setNickname(nickname);
        profile.setAvatarUrl(avatarUrl);
        profile.setCoverUrl(coverUrl);
        profile.setGender(gender);
        profile.setBriefing(briefing);
        return profile;
    }

    public Stats getStats() {
        Stats stats = new Stats();
        stats.setFollowers(followers);
        stats.setFollowing(following);
        stats.setPoints(points);
        stats.setLikes(likes);
        stats.setViews(views);
        return stats;
    }

    public Details getDetails() {
        Details details = new Details();
        details.setGender(gender);
        details.setBirthday(birthday);
        details.setBriefing(briefing);
        details.setPhoneNumber(phoneNumber);
        details.setEmail(email);
        details.setDistrict(district);
        details.setCommunity(community);
        details.setAddress(address);
        return details;
    }

    public NewSession getNewSession() {
        NewSession newSession = new NewSession();
        newSession.setNickname(nickname);
        newSession.setAvatarUrl(avatarUrl);
        return newSession;
    }
}
