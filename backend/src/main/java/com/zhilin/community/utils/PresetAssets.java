package com.zhilin.community.utils;

import java.security.SecureRandom;
import java.util.List;
import java.util.Map;

/**
 * 知趣社区内置精选预设头像与个人主页封面资源清单（托管于 /uploads/presets/**）
 */
public final class PresetAssets {
    private static final SecureRandom RANDOM = new SecureRandom();

    public static final String DEFAULT_COVER_URL = "/uploads/presets/covers/cover-01.jpg";

    public static final List<Map<String, String>> PRESET_AVATARS = List.of(
            Map.of("id", "avatar-01", "name", "晴空少年", "url", "/uploads/presets/avatars/avatar-01.png"),
            Map.of("id", "avatar-02", "name", "暖阳少女", "url", "/uploads/presets/avatars/avatar-02.png"),
            Map.of("id", "avatar-03", "name", "清风学长", "url", "/uploads/presets/avatars/avatar-03.png"),
            Map.of("id", "avatar-04", "name", "元气甜桃", "url", "/uploads/presets/avatars/avatar-04.png"),
            Map.of("id", "avatar-05", "name", "云朵漫游", "url", "/uploads/presets/avatars/avatar-05.png"),
            Map.of("id", "avatar-06", "name", "奶油绘手", "url", "/uploads/presets/avatars/avatar-06.png"),
            Map.of("id", "avatar-07", "name", "森系旅人", "url", "/uploads/presets/avatars/avatar-07.png"),
            Map.of("id", "avatar-08", "name", "星光少女", "url", "/uploads/presets/avatars/avatar-08.png")
    );

    public static final List<Map<String, String>> PRESET_COVERS = List.of(
            Map.of("id", "cover-01", "name", "晴空建筑", "tag", "默认", "url", "/uploads/presets/covers/cover-01.jpg"),
            Map.of("id", "cover-02", "name", "暖光叶影", "tag", "光影", "url", "/uploads/presets/covers/cover-02.jpg"),
            Map.of("id", "cover-03", "name", "晴日庭院", "tag", "插画", "url", "/uploads/presets/covers/cover-03.jpg"),
            Map.of("id", "cover-04", "name", "几何云端", "tag", "活力", "url", "/uploads/presets/covers/cover-04.jpg"),
            Map.of("id", "cover-05", "name", "森系木栈", "tag", "自然", "url", "/uploads/presets/covers/cover-05.jpg"),
            Map.of("id", "cover-06", "name", "晨雾秋湖", "tag", "静谧", "url", "/uploads/presets/covers/cover-06.jpg")
    );

    private PresetAssets() {
    }

    public static String pickRandomAvatarUrl() {
        int idx = RANDOM.nextInt(PRESET_AVATARS.size());
        return PRESET_AVATARS.get(idx).get("url");
    }
}
