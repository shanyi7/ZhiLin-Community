<template>
    <div class="edit-profile">
        <el-container>
            <el-main>
                <div class="card-container">
                    <el-card class="box-card" shadow="never">
                        <template #header>
                            <div class="clearfix">
                                <span>修改信息</span>
                            </div>
                        </template>
                        <el-form :model="form" label-width="100px" ref="formRef" :rules="rules">
                            <el-form-item label="昵称：" prop="nickname">
                                <el-input v-model="form.nickname" placeholder="请输入昵称" clearable></el-input>
                            </el-form-item>
                            <el-form-item label="头像：">
                                <div class="avatar-uploader" @click="triggerFileUpload">
                                    <img v-if="form.imageUrl" :src="form.imageUrl" class="avatar" />
                                    <div v-else class="avatar-placeholder">
                                        <el-icon>
                                            <Plus />
                                        </el-icon>
                                    </div>
                                </div>
                                <input type="file" ref="fileInput" accept="image/*" @change="handleAvatarChange"
                                    style="display: none;">
                            </el-form-item>
                            <el-form-item label="性别：" prop="gender" for="gender-male" id="gender-label">
                                <el-radio-group v-model="form.gender" role="radiogroup" aria-labelledby="gender-label">
                                    <el-radio :value="0" id="gender-male" aria-label="男性">男</el-radio>
                                    <el-radio :value="1" id="gender-female" aria-label="女性">女</el-radio>
                                </el-radio-group>
                            </el-form-item>
                            <el-form-item label="简介：" prop="bio" class="custom-bio-form-item">
                                <el-input type="textarea" v-model="form.bio" :rows="4" placeholder="请输入简介"
                                    @input="updateBioCount"></el-input>
                                <p v-if="form.bio" class="bio-count">{{ form.bio.length }}/100 字</p>
                            </el-form-item>
                            <el-form-item label="手机：" prop="phone">
                                <div style="display: inline-flex; align-items: center; gap: 8px;">
                                    <span v-if="phoneBound">{{ '已绑定：' + form.phone }}</span>
                                    <el-button @click="showBindDialog('phone')" :type="'primary'" link>
                                        {{ phoneBound ? '点击换绑' : '点击绑定手机' }}
                                    </el-button>
                                </div>
                            </el-form-item>

                            <el-form-item label="邮箱：" prop="email">
                                <div style="display: inline-flex; align-items: center; gap: 8px;">
                                    <span v-if="emailBound">{{ '已绑定：' + form.email }}</span>
                                    <el-button @click="showBindDialog('email')" :type="'primary'" link>
                                        {{ emailBound ? '点击换绑' : '点击绑定邮箱' }}
                                    </el-button>
                                </div>
                            </el-form-item>
                            <el-form-item label="生日：" prop="birthday">
                                <el-date-picker v-model="form.birthday" type="date"
                                    placeholder="请选择日期"></el-date-picker>
                            </el-form-item>
                            <el-form-item label="地区：" prop="region">
                                <el-cascader v-model="form.region" :options="pcaTextArr" placeholder="请选择省市区"
                                    style="width: 100%" />
                            </el-form-item>
                            <el-form-item label="兴趣圈子：" prop="community">
                                <el-input v-model="form.community" placeholder="例如：校园摄影、数码极客、城市漫游" clearable></el-input>
                            </el-form-item>
                            <el-form-item label="常驻地点：" prop="address">
                                <el-input v-model="form.address" placeholder="选填，例如学校或所在城市" clearable></el-input>
                            </el-form-item>
                            <el-form-item>
                                <el-button type="primary" @click="submitForm">保存</el-button>
                                <el-button @click="cancelEdit">取消</el-button>
                            </el-form-item>
                        </el-form>
                    </el-card>
                </div>
            </el-main>
            <el-dialog v-model="bindDialog.visible" :title="`绑定${bindDialog.type === 'phone' ? '手机' : '邮箱'}`"
                width="440px" append-to-body class="bind-dialog">
                <el-form :model="bindForm" :rules="bindRules">
                    <!-- 手机号输入 -->
                    <el-form-item v-if="bindDialog.type === 'phone'" prop="account">
                        <el-input v-model="bindForm.account" placeholder="请输入手机号" :prefix-icon="Iphone">
                            <template #append>
                                <el-button @click="sendVerifyCode" :disabled="!canSendCode" link>
                                    {{ countdown > 0 ? `${countdown}s后重发` : '获取验证码' }}
                                </el-button>
                            </template>
                        </el-input>
                    </el-form-item>

                    <!-- 邮箱输入 -->
                    <el-form-item v-else prop="account">
                        <el-input v-model="bindForm.account" placeholder="请输入邮箱" :prefix-icon="Message">
                            <template #append>
                                <el-button @click="sendVerifyCode" :disabled="!canSendCode" link>
                                    {{ countdown > 0 ? `${countdown}s后重发` : '获取验证码' }}
                                </el-button>
                            </template>
                        </el-input>
                    </el-form-item>

                    <!-- 验证码输入 -->
                    <el-form-item prop="code">
                        <el-input v-model="bindForm.code" placeholder="请输入6位验证码" :prefix-icon="Key">
                        </el-input>
                    </el-form-item>
                </el-form>

                <template #footer>
                    <el-button type="primary" @click="confirmBind">立即绑定</el-button>
                    <el-button @click="bindDialog.visible = false">取消</el-button>
                </template>
            </el-dialog>
        </el-container>
    </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Iphone, Message, Key } from '@element-plus/icons-vue';
import axios from '@/services/axios'
import { pcaTextArr } from 'element-china-area-data'
import { useUserStore } from '@/stores/user';


let timer = null;
const countdown = ref(0);
const router = useRouter();
const formRef = ref(null);
const fileInput = ref(null); // 定义文件输入框的引用
const chatNumber = JSON.parse(localStorage.getItem('userInfo')).chatNumber;
const phoneBound = computed(() => !!form.phone)
const emailBound = computed(() => !!form.email)
const userStore = useUserStore();
const bindDialog = reactive({
    visible: false,
    type: 'email' // phone|email
});

const bindForm = reactive({
    account: '',
    code: ''
});

const form = reactive({
    nickname: '',
    imageUrl: '',
    gender: null,
    bio: '',
    phone: '',
    email: '',
    region: [],
    birthday: '',
    community: '',
    address: '',
    tempAvatar: ''
});

const rules = reactive({
    nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
    gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
    bio: [{ max: 100, message: '简介不能超过100个字符', trigger: 'change' }]
});


// 验证规则
const bindRules = {
    account: [
        {
            validator: (rule, value, callback) => {
                const isPhone = bindDialog.type === 'phone';
                const reg = isPhone ? /^1[3-9]\d{9}$/ : /^\w+@[a-z0-9]+\.[a-z]{2,4}$/i;
                if (!reg.test(value)) {
                    callback(new Error(isPhone ? '手机号格式错误' : '邮箱格式错误'));
                } else {
                    callback();
                }
            },
            trigger: 'blur'
        }
    ],
    code: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { pattern: /^\d{6}$/, message: '验证码为6位数字', trigger: 'blur' }
    ]
};

// 显示弹窗
const showBindDialog = (type) => {
    bindDialog.type = type;
    bindDialog.visible = true;
    bindForm.account = '';
    bindForm.code = '';
};
onMounted(async () => {
    loadUserProfile()
    // const res = await axios.get('/user/address')
    // form.region = res.data.split('/')
})
const loadUserProfile = async () => {
    try {
        const { data } = await axios.get(`/user/profile/${chatNumber}`)
        const { data: details } = await axios.get(`/user/info/${chatNumber}`)
        Object.assign(form, {
            nickname: data.nickname,
            imageUrl: data.avatarUrl,
            gender: data.gender === 'male' ? 0 : 1,
            bio: data.briefing,
            phone: details.phoneNumber,
            email: details.email,
            region: details.district ? details.district.split('/') : [],
            birthday: details.birthday ? new Date(details.birthday) : null,
            community: details.community,
            address: details.address
        })
    } catch (error) {
        handleApiError(error, '用户信息加载失败')
    }
}

// 发送验证码
const sendVerifyCode = async () => {
    try {
        const paramKey = bindDialog.type === 'phone' ? 'phone' : 'email'
        const isBindable = await axios.get(`/verify/bindable`, {
            params: {
                [paramKey]: bindForm.account
            }
        })
        if (isBindable.code !== 1) {
            ElMessage.error(isBindable.msg)
            return
        }

        // 调用发送验证码接口
        await axios.post('/send-code', {
            type: bindDialog.type,
            account: bindForm.account,
            kind: 'BIND_ACCOUNT'
        });

        // 启动倒计时
        countdown.value = 60;
        timer = setInterval(() => {
            if (countdown.value > 0) {
                countdown.value--;
            } else {
                clearInterval(timer);
            }
        }, 1000);

        ElMessage.success('验证码已发送');
    } catch (error) {
        handleApiError(error, '验证码发送失败');
    }
};

// 提交绑定
const confirmBind = async () => {
    try {
        const res = await axios.post('/verify-code', {
            account: bindForm.account,
            code: bindForm.code
        })
        if (res.code !== 1) {
            ElMessage.error(res.msg)
            return
        }
        await axios.post('/user/bind', {
            account: bindForm.account,
            chatNumber: chatNumber,
        })
        // 更新本地数据
        bindDialog.type === 'phone'
            ? form.phone = bindForm.account
            : form.email = bindForm.account

        ElMessage.success('绑定成功')
        bindDialog.visible = false
    } catch (error) {
        handleApiError(error, '绑定失败')
    }
}

// 计算属性控制发送按钮
const canSendCode = computed(() => {
    return bindForm.account && !countdown.value &&
        (bindDialog.type === 'phone' ?
            /^1[3-9]\d{9}$/.test(bindForm.account) :
            /^\w+@\w+\.\w+$/.test(bindForm.account)
        );
});

// 触发文件上传
const triggerFileUpload = () => {
    fileInput.value.click();
};

// 处理头像上传
const handleAvatarChange = async (event) => {
    const file = event.target.files[0]
    if (!file) return

    try {
        // 前端预览
        const previewUrl = URL.createObjectURL(file)
        form.imageUrl = previewUrl

        // 实际上传
        const formData = new FormData()
        formData.append('image', file)
        const { data: uploadData } = await axios.post(`/upload/image`, formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        })
        form.tempAvatar = uploadData
        const newAvatarUrl = uploadData;
        // 更新用户信息
        await axios.put(`/user/update-avatar/${chatNumber}`, { avatarUrl: newAvatarUrl });
        ElMessage.success('头像上传成功')
    } catch (error) {
        handleApiError(error, '头像上传失败')
    }
}

// 动态更新简介字数统计
const updateBioCount = () => {
    if (form.bio.length > 100) {
        form.bio = form.bio.slice(0, 100); // 截断到100个字符
    }
};

// 提交表单
const submitForm = async () => {
    try {
        await formRef.value.validate()
        const regionStr = form.region.join('/') // 转换为省市区字符串
        const payload = {
            chatNumber: chatNumber,
            nickname: form.nickname,
            avatarUrl: form.tempAvatar || form.imageUrl,
            gender: form.gender === 0 ? 'male' : 'female',
            briefing: form.bio,
            district: regionStr,
            birthday: form.birthday,
            community: form.community,
            address: form.address
        }

        await axios.put(`/user/update`, payload)
        ElMessage.success('资料保存成功')
        userStore.updateProfile({
            nickname: form.nickname,
            avatarUrl: form.tempAvatar || form.imageUrl
        })
        router.push({
            name: 'UserProfile',
            params: { chatNumber },
        })
    } catch (error) {
        handleApiError(error, '保存失败')
    }
}

// 取消编辑
const cancelEdit = () => {
    router.push({ name: 'UserProfile', params: { chatNumber: chatNumber } });
};

const handleApiError = (error, defaultMsg) => {
    console.error('API Error:', error);
    const message = error.response?.data?.msg || error.response?.data?.message || defaultMsg;
    ElMessage.error(message);
};
</script>

<style scoped>
.edit-profile {
    height: auto;
    display: flex;
    flex-direction: column;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 20px;
    height: 60px;
    background-color: #304156;
    color: white;
}

.logo {
    cursor: pointer;
    display: flex;
    align-items: center;
}

.title {
    font-size: 30px;
    font-family: 'Great Vibes', cursive;
    letter-spacing: 2px;
    margin: 0;
    white-space: nowrap;
}

.nav-menu {
    width: 100%;
    display: flex;
    align-items: center;
    justify-content: flex-end;
}

.el-sub-menu .el-menu-item {
    width: 100%;
}

.user-info .user-info-inner {
    display: flex;
    align-items: center;
    height: 100%;
    justify-content: space-between;
}

.avatar-with-border {
    border: 2px solid #606266;
    background-color: #909399;
    color: white;
    padding: 5px;
    border-radius: 50%;
}

.card-container {
    /* 增加上边距以避免卡片与导航栏紧贴 */
    margin-top: 10px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    /* 垂直居中 */
    height: auto;
    /* 减去header的高度和上边距 */

}

.box-card {
    width: 100%;
    max-width: 780px;
    overflow: hidden;
    border-radius: 8px;
    padding: 8px;
    border: 1px solid var(--zl-border);
}

.custom-bio-form-item {
    position: relative;
    /* 使内部元素能够相对定位 */
}

.custom-bio-form-item .bio-count {
    position: absolute;
    bottom: -40px;
    /* 调整到输入框下方 */
    right: 0;
    /* 靠右对齐 */
    color: #666666;
    /* 设置字体颜色为暗灰色 */
    font-size: 12px;
    /* 可选：根据需要调整字体大小 */
}

.bind-dialog {
    .el-dialog__header {
        border-bottom: 1px solid #eee;
        margin-bottom: 20px;
    }

    .el-input__inner {
        padding-left: 40px;
    }

    .el-input__prefix {
        left: 10px;
        color: #999;
    }

    .el-form-item {
        margin-bottom: 25px;

        &__content {
            position: relative;

            .el-input-group__append {
                background: none;
                border: none;
                padding: 0 15px;
            }
        }
    }

    .verify-btn {
        width: 100%;
        height: 40px;
        margin-top: 15px;
    }
}

.bind-dialog .el-button[disabled] {
    opacity: 0.6;
    cursor: not-allowed;
}

/* 状态提示样式 */
.bind-status {
    padding: 10px;
    border-radius: 4px;

    &.unbind {
        background: #fef0f0;
        color: #f56c6c;
    }

    &.binded {
        background: #f0f9eb;
        color: #67c23a;
    }
}

.avatar-uploader {
    width: 120px;
    height: 120px;
    border: 1px dashed #ccc;
    /* 默认边框 */
    display: flex;
    justify-content: center;
    align-items: center;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: border-color 0.3s ease;
    /* 平滑过渡效果 */
}

.avatar-uploader:hover {
    border-color: #409eff;
    /* 悬停时边框颜色 */
}

.avatar-uploader .avatar {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.avatar-uploader .avatar-placeholder {
    text-align: center;
    color: #ccc;
    /* 可选：调整未上传时图标的颜色 */
}

.avatar-uploader:hover::after {
    content: "点击更换头像";
    position: absolute;
    background: rgba(0, 0, 0, 0.6);
    color: white;
    padding: 4px 8px;
    border-radius: 4px;
}

.avatar-uploader .avatar-placeholder .el-icon {
    font-size: 36px;
    margin-bottom: 8px;
}

.input-field {
    width: 90%;
    /* 确保输入框占据整个可用宽度 */
    height: 40px;
    /* 固定高度 */
    padding: 0px;
    /* 内边距 */
    font-size: 16px;
    /* 字体大小 */
    border-radius: 5px;
    /* 圆角 */
    border: 1px solid #dcdfe6;
    /* 边框颜色 */
    transition: border-color 0.3s ease;
    /* 平滑过渡 */
}

.input-field:focus {
    border-color: #409eff;
    /* 聚焦时改变边框颜色 */
}
</style>