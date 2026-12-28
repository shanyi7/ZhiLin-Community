<template>
    <div class="settings-view">
        <div class="account-settings">
            <el-page-header :icon="DArrowLeft" @back="$router.go(-1)" content="账号设置" class="custom-page-header">
                <template #content>
                    <div class="header-content">
                        <el-icon class="header-icon">
                            <Setting />
                        </el-icon>
                        <span class="header-title">账号设置</span>
                    </div>
                </template>
            </el-page-header>
            <el-tabs v-model="activeTab" style="margin-top: 20px;">
                <el-tab-pane label="账户安全" name="security">
                    <AccountSecurity />
                </el-tab-pane>
                <el-tab-pane label="隐私设置" name="privacy">
                    <PrivacySettings />
                </el-tab-pane>
                <el-tab-pane label="偏好设置" name="preferences">
                    <PreferenceSettings />
                </el-tab-pane>
                <el-tab-pane label="支付设置" name="payment">
                    <PaymentSettings />
                </el-tab-pane>
                <el-tab-pane label="帮助与支持" name="support">
                    <HelpAndSupport />
                </el-tab-pane>
            </el-tabs>
        </div>
    </div>
</template>

<script>
import { ref } from 'vue';
import AccountSecurity from './AccountSecurity.vue';
import PrivacySettings from './PrivacySettings.vue';
import PreferenceSettings from './PreferenceSettings.vue';
import PaymentSettings from './PaymentSettings.vue';
import HelpAndSupport from './HelpAndSupport.vue';
import { DArrowLeft } from '@element-plus/icons-vue';

export default {
    components: {
        AccountSecurity,
        PrivacySettings,
        PreferenceSettings,
        PaymentSettings,
        HelpAndSupport
    },
    setup() {
        const activeTab = ref('security');
        return {
            activeTab,
            DArrowLeft,
        };
    }
};
</script>
<style scoped>
.settings-view {
    display: flex;
    flex-direction: column;
    /* min-height: 100vh; */
    background-color: #f5f6f8;
}

.account-settings {
    width: 75%;
    height: auto;
    max-width: 1200px;
    min-height: 600px;
    margin: 20px auto;
    padding: 30px;
    background-color: #fff;
    border-radius: 12px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.custom-page-header {
    padding: 20px 24px;
    background: linear-gradient(145deg, #f8f9fa 0%, #ffffff 100%);
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    margin-bottom: 24px;
    position: relative;
    overflow: hidden;
}

.custom-page-header::before {
    content: "";
    position: absolute;
    left: 0;
    top: 0;
    height: 100%;
    width: 4px;
    background: #1a73e8;
    border-radius: 0 4px 4px 0;
}

/* 返回按钮样式 */
:deep(.el-page-header__left) {
    margin-right: 16px;
    transition: all 0.3s;
}

:deep(.el-page-header__left:hover) {
    transform: translateX(-4px);
}

:deep(.el-page-header__left .el-icon) {
    font-size: 20px;
    color: #606266;
    padding: 8px;
    border-radius: 50%;
    background: rgba(0, 0, 0, 0.03);
    transition: all 0.3s;
}

:deep(.el-page-header__left:hover .el-icon) {
    color: #1a73e8;
    background: rgba(26, 115, 232, 0.05);
    box-shadow: 0 2px 8px rgba(26, 115, 232, 0.12);
}

/* 标题内容样式 */
.header-content {
    display: flex;
    align-items: center;
    gap: 12px;
}

.header-icon {
    font-size: 28px;
    color: #1a73e8;
    padding: 8px;
    background: rgba(26, 115, 232, 0.1);
    border-radius: 8px;
}

.header-title {
    /* font-size: 12px; */
    font-weight: 600;
    color: #1f2d3d;
    letter-spacing: 0.5px;
    position: relative;
    padding-bottom: 4px;
}

.header-title::after {
    content: "";
    position: absolute;
    bottom: 0;
    left: 0;
    width: 75px;
    height: 2px;
    background: #1a73e8;
    border-radius: 2px;
}

/* 响应式调整 */
@media (max-width: 768px) {
    .custom-page-header {
        padding: 16px;
        margin-bottom: 16px;
    }

    .header-icon {
        font-size: 24px;
        padding: 6px;
    }

    .header-title {
        font-size: 20px;
    }

    :deep(.el-page-header__left .el-icon) {
        font-size: 18px;
        padding: 6px;
    }
}

.header-actions {
    display: flex;
    align-items: center;
    gap: 12px;
}

:deep(.el-page-header__header) {
    display: flex;
    justify-content: space-between;
    align-items: center;
    width: 100%;
}

:deep(.el-page-header__content) {
    flex: 1;
}

:deep(.el-page-header__extra) {
    margin-left: auto;
}
</style>
