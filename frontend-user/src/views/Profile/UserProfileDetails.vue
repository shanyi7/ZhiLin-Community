<template>
    <div class="user-info">
        <div class="header">
            <h3>基本信息</h3>
            <el-button link type="primary" @click="editProfile">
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
        <hr style="margin: 20px 0; border: none; height: 0.5px; background-color: #ddd;">
        <div class="header">
            <h3>社区信息</h3>
            <el-button link type="primary" @click="editProfile">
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
import { reactive, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import axios from '@/services/axios'


const router = useRouter();
const chatNumber = JSON.parse(localStorage.getItem('userInfo')).chatNumber;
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

const basicInfo = computed(() => [
    { label: '性别', value: state.userInfo.gender || '暂无' },
    { label: '简介', value: state.userInfo.briefing || '暂无' },
    { label: '手机', value: state.userInfo.phone || '暂无' },
    { label: '邮箱', value: state.userInfo.email || '暂无' },
    { label: '地区', value: state.userInfo.region || '暂无' },
    { label: '生日', value: state.userInfo.birthday || '暂无' },
]);

const communityInfo = computed(() => [
    { label: '隶属社区', value: state.userInfo.community || '暂无' },
    { label: '详细地址', value: state.userInfo.local || '暂无' },
]);
onMounted(async () => {
    await loadUserInfo();
});
const loadUserInfo = async () => {
    try {
        state.loading = true;
        const { data } = await axios.get(`/user/info/${chatNumber}`);
        state.userInfo = {
            gender: genderConverter.toCN(data.gender),
            briefing: data.briefing || '这个人很懒，什么都没留下~',
            phone: data.phoneNumber || '暂无',
            email: data.email || '暂无',
            region: data.district || '暂无',
            birthday: data.birthday || '暂无',
            community: data.community || '暂无',
            local: data.address || '暂无',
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
            [null, '未知'],
            [undefined, '未知']
        ])
        return map.get(gender?.toLowerCase()) || '未知'
    },
    toEN: (cn) => {
        const reverseMap = new Map([
            ['男', 'male'],
            ['女', 'female']
        ])
        return reverseMap.get(cn) || ''
    }
}
const handleApiError = (error, defaultMsg) => {
    console.error('API Error:', error);
    const message = error.response?.data?.message || defaultMsg;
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