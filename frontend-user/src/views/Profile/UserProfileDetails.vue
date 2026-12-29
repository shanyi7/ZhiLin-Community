<template>
    <div class="user-info">
        <div class="header">
            <h3>基本信息</h3>
            <el-button v-if="isOwnProfile" link type="primary" @click="editProfile">
                <el-icon>
                    <Edit />
                </el-icon>
                编辑
            </el-button>
        </div>
        <el-row :gutter="20" v-for="(item, index) in basicInfo" :key="index" style="margin-bottom: 15px;">
            <el-col :span="6">{{ item.label }}</el-col>
            <el-col :span="18">{{ item.value }}</el-col>
        </el-row>
        <hr style="margin: 20px 0; border: none; height: 1px; background-color: var(--zl-border-light);">
        <div class="header">
            <h3>更多资料</h3>
            <el-button v-if="isOwnProfile" link type="primary" @click="editProfile">
                <el-icon>
                    <Edit />
                </el-icon>
                编辑
            </el-button>
        </div>
        <el-row :gutter="20" v-for="(item, index) in communityInfo" :key="index" style="margin-bottom: 15px;">
            <el-col :span="6">{{ item.label }}</el-col>
            <el-col :span="18">{{ item.value }}</el-col>
        </el-row>
    </div>
</template>

<script setup>
import { reactive, computed, onMounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Edit } from '@element-plus/icons-vue';
import { useUserStore } from '@/stores/user';
import axios from '@/services/axios'


const route = useRoute();
const router = useRouter();
const userStore = useUserStore();
const chatNumber = computed(() => route.params.chatNumber || userStore.userInfo.chatNumber);
const isOwnProfile = computed(() => String(chatNumber.value || '') === String(userStore.userInfo.chatNumber || ''));
const state = reactive({
    userInfo: {
        gender: '',
        briefing: '',
        phone: '',
        email: '',
        region: '',
        birthday: '',
        community: '',
        local: '',
    },
    loading: false,
});

const editProfile = () => {
    // 跳转到编辑个人资料页面
    router.push('/hub/profile/edit');
};

const basicInfo = computed(() => {
    const rows = [
        { label: '性别', value: state.userInfo.gender || '暂无' },
        { label: '简介', value: state.userInfo.briefing || '暂无' },
        { label: '地区', value: state.userInfo.region || '暂无' }
    ]
    if (isOwnProfile.value) {
        rows.splice(
            2,
            0,
            { label: '手机', value: state.userInfo.phone || '暂无' },
            { label: '邮箱', value: state.userInfo.email || '暂无' }
        )
        rows.push({ label: '生日', value: state.userInfo.birthday || '暂无' })
    }
    return rows
})

const communityInfo = computed(() => {
    const rows = [{ label: '兴趣圈子', value: state.userInfo.community || '暂未填写' }]
    if (isOwnProfile.value) {
        rows.push({ label: '常驻地点', value: state.userInfo.local || '暂未填写' })
    }
    return rows
})
watch(chatNumber, () => {
    if (chatNumber.value) loadUserInfo();
});
onMounted(async () => {
    await loadUserInfo();
});
const loadUserInfo = async () => {
    try {
        state.loading = true;
        const { data } = await axios.get(`/user/info/${chatNumber.value}`);
        state.userInfo = {
            gender: genderConverter.toCN(data.gender),
            briefing: data.briefing || '这个人很懒，什么都没留下~',
            phone: data.phoneNumber || '',
            email: data.email || '',
            region: data.district || '',
            birthday: data.birthday || '',
            community: data.community || '',
            local: data.address || '',
        };
    } catch (error) {
        handleApiError(error, '无法加载用户资料');
    } finally {
        state.loading = false;
    }
};
const genderConverter = {
    toCN: (gender) => {
        const map = new Map([
            ['male', '男'],
            ['female', '女'],
            [null, '保密'],
            [undefined, '保密']
        ])
        return map.get(gender?.toLowerCase()) || '保密'
    }
}
const handleApiError = (error, defaultMsg) => {
    console.error('API Error:', error);
    if (error?.isAxiosError || error?.message === 'NOT_LOGIN') return;
    const message = error.response?.data?.msg || error.response?.data?.message || defaultMsg;
    ElMessage.error(message);
};
</script>

<style scoped>
.user-info {
    padding: 20px;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
}
</style>