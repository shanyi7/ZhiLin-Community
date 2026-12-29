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
                                <el-input v-model="form.nickname" placeholder="请输入昵称" maxlength="20" clearable></el-input>
                            </el-form-item>
                            <el-form-item label="头像：">
                                <div class="media-edit-row">
                                    <div class="avatar-uploader" @click="showAvatarPicker = true">
                                        <img
                                            v-if="form.imageUrl"
                                            :src="form.imageUrl"
                                            class="avatar"
                                            alt="头像"
                                            @error="(e) => (e.target.src = defaultAvatar)"
                                        />
                                        <div v-else class="avatar-placeholder">
                                            <el-icon>
                                                <Plus />
                                            </el-icon>
                                        </div>
                                    </div>
                                    <div class="media-edit-meta">
                                        <el-button plain size="small" @click="showAvatarPicker = true">
                                            更换头像
                                        </el-button>
                                        <p class="media-edit-tip">可选 8 款官方青年插画头像，或上传本地照片自由裁剪</p>
                                    </div>
                                </div>
                            </el-form-item>
                            <el-form-item label="主页封面：">
                                <div class="cover-edit-field">
                                    <div class="cover-preview-box" @click="showCoverPicker = true">
                                        <img
                                            :src="form.coverUrl || profileCoverImg"
                                            alt="主页封面"
                                            class="cover-preview-img"
                                            @error="(e) => (e.target.src = profileCoverImg)"
                                        />
                                        <span class="cover-preview-mask">点击更换封面</span>
                                    </div>
                                    <div class="cover-edit-actions">
                                        <el-button plain size="small" @click="showCoverPicker = true">
                                            挑选预设 / 上传封面
                                        </el-button>
                                        <span class="media-edit-tip">未设置时展示默认封面，保存后同步更新至主页与侧边栏</span>
                                    </div>
                                </div>
                            </el-form-item>
                            <el-form-item label="性别：" prop="gender" id="gender-label">
                                <el-radio-group v-model="form.gender" role="radiogroup" aria-labelledby="gender-label">
                                    <el-radio value="male" id="gender-male">男</el-radio>
                                    <el-radio value="female" id="gender-female">女</el-radio>
                                    <el-radio value="unknown" id="gender-unknown">保密</el-radio>
                                </el-radio-group>
                            </el-form-item>
                            <el-form-item label="简介：" prop="bio" class="custom-bio-form-item">
                                <div class="bio-field">
                                    <el-input type="textarea" v-model="form.bio" :rows="4" maxlength="100"
                                        placeholder="请输入简介" @input="updateBioCount"></el-input>
                                    <p class="bio-count">{{ (form.bio || '').length }}/100 字</p>
                                </div>
                            </el-form-item>
                            <el-form-item label="手机：" prop="phone">
                                <div style="display: inline-flex; align-items: center; gap: 8px;">
                                    <span v-if="phoneBound">{{ '已绑定：' + form.phone }}</span>
                                    <el-button @click="showBindDialog('phone')" type="primary" link>
                                        {{ phoneBound ? '点击换绑' : '点击绑定手机' }}
                                    </el-button>
                                </div>
                            </el-form-item>

                            <el-form-item label="邮箱：" prop="email">
                                <div style="display: inline-flex; align-items: center; gap: 8px;">
                                    <span v-if="emailBound">{{ '已绑定：' + form.email }}</span>
                                    <el-button @click="showBindDialog('email')" type="primary" link>
                                        {{ emailBound ? '点击换绑' : '点击绑定邮箱' }}
                                    </el-button>
                                </div>
                            </el-form-item>
                            <el-form-item label="生日：" prop="birthday">
                                <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD"
                                    placeholder="请选择日期"></el-date-picker>
                            </el-form-item>
                            <el-form-item label="地区：" prop="region">
                                <el-cascader v-model="form.region" :options="pcaTextArr" placeholder="请选择省市区"
                                    clearable style="width: 100%" />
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
            <el-dialog v-model="bindDialog.visible" title="绑定邮箱"
                width="440px" append-to-body class="bind-dialog">
                <el-form ref="bindFormRef" :model="bindForm" :rules="bindRules">
                    <el-form-item prop="account">
                        <el-input v-model="bindForm.account" placeholder="请输入邮箱" :prefix-icon="Message">
                            <template #append>
                                <el-button @click="sendVerifyCode" :disabled="!canSendCode || sendingCode" link>
                                    {{ countdown > 0 ? `${countdown}s后重发` : (sendingCode ? '发送中...' : '获取验证码') }}
                                </el-button>
                            </template>
                        </el-input>
                    </el-form-item>

                    <el-form-item prop="code">
                        <el-input v-model="bindForm.code" placeholder="请输入6位验证码" maxlength="6" :prefix-icon="Key">
                        </el-input>
                    </el-form-item>
                </el-form>

                <template #footer>
                    <el-button type="primary" :loading="bindingSubmit" @click="confirmBind">立即绑定</el-button>
                    <el-button @click="bindDialog.visible = false">取消</el-button>
                </template>
            </el-dialog>

            <CoverPickerDialog
                v-model="showCoverPicker"
                :chat-number="String(chatNumber || '')"
                :current-cover-url="form.coverUrl"
                :avatar-url="form.imageUrl"
                @updated="handleCoverUpdated"
            />
            <AvatarPickerDialog
                v-model="showAvatarPicker"
                :chat-number="String(chatNumber || '')"
                :current-avatar-url="form.imageUrl"
                @updated="handleAvatarPresetUpdated"
                @upload-file="handleLocalAvatarFile"
            />
            <AvatarCropper
                v-model:dialogVisibleCropper="showCropper"
                :initialImage="selectedImage"
                @confirm="handleCropComplete"
            />
        </el-container>
    </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Message, Key } from '@element-plus/icons-vue'
import axios from '@/services/axios'
import { pcaTextArr } from 'element-china-area-data'
import { useUserStore } from '@/stores/user'
import { uploadImage, updateAvatar } from '@/api/user'
import CoverPickerDialog from '@/components/profile/CoverPickerDialog.vue'
import AvatarPickerDialog from '@/components/profile/AvatarPickerDialog.vue'
import AvatarCropper from '@/components/cropper/AvatarCropper.vue'
import defaultAvatar from '@/assets/images/avatar/default.jpg'
import profileCoverImg from '@/assets/images/editorial/profile-cover.jpg'

const EMAIL_REGEX = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/

let timer = null
const countdown = ref(0)
const sendingCode = ref(false)
const bindingSubmit = ref(false)
const showCoverPicker = ref(false)
const showAvatarPicker = ref(false)
const showCropper = ref(false)
const selectedImage = ref(null)
const router = useRouter()
const formRef = ref(null)
const bindFormRef = ref(null)
const userStore = useUserStore()
const chatNumber = computed(() => userStore.userInfo.chatNumber)
const phoneBound = computed(() => !!form.phone)
const emailBound = computed(() => !!form.email)

const bindDialog = reactive({
    visible: false,
    type: 'email'
})

const bindForm = reactive({
    account: '',
    code: ''
})

const form = reactive({
    nickname: '',
    imageUrl: '',
    coverUrl: '',
    gender: 'unknown',
    bio: '',
    phone: '',
    email: '',
    region: [],
    birthday: '',
    community: '',
    address: '',
    tempAvatar: ''
})

const rules = reactive({
    nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
    bio: [{ max: 100, message: '简介不能超过100个字符', trigger: 'change' }]
})

const bindRules = {
    account: [
        {
            validator: (_rule, value, callback) => {
                if (!EMAIL_REGEX.test((value || '').trim())) {
                    callback(new Error('请输入有效的邮箱地址'))
                } else {
                    callback()
                }
            },
            trigger: 'blur'
        }
    ],
    code: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { pattern: /^\d{6}$/, message: '验证码为6位数字', trigger: 'blur' }
    ]
}

const showBindDialog = (type) => {
    if (type === 'phone') {
        ElMessage.info('手机短信换绑功能暂未开放，敬请期待')
        return
    }
    bindDialog.type = 'email'
    bindDialog.visible = true
    bindForm.account = ''
    bindForm.code = ''
    bindFormRef.value?.clearValidate()
}

onMounted(async () => {
    if (chatNumber.value) {
        await loadUserProfile()
    }
})

onBeforeUnmount(() => {
    if (timer) clearInterval(timer)
})

const loadUserProfile = async () => {
    try {
        const { data } = await axios.get(`/user/profile/${chatNumber.value}`)
        const { data: details } = await axios.get(`/user/info/${chatNumber.value}`)
        Object.assign(form, {
            nickname: data.nickname || '',
            imageUrl: data.avatarUrl || defaultAvatar,
            coverUrl: data.coverUrl || '',
            gender: data.gender === 'male' || data.gender === 'female' ? data.gender : 'unknown',
            bio: data.briefing || '',
            phone: details.phoneNumber || '',
            email: details.email || '',
            region: details.district ? details.district.split('/') : [],
            birthday: details.birthday || '',
            community: details.community || '',
            address: details.address || ''
        })
    } catch (error) {
        handleApiError(error, '用户信息加载失败')
    }
}

const sendVerifyCode = async () => {
    if (sendingCode.value || countdown.value > 0) return
    const email = bindForm.account.trim()
    if (!EMAIL_REGEX.test(email)) {
        ElMessage.warning('请输入有效的邮箱地址')
        return
    }
    sendingCode.value = true
    try {
        const isBindable = await axios.get('/verify/bindable', {
            params: { email }
        })
        if (isBindable.code !== 1) {
            ElMessage.error(isBindable.msg || '该邮箱暂不可绑定')
            return
        }

        const sendRes = await axios.post('/send-code', {
            type: 'email',
            account: email,
            kind: 'BIND_ACCOUNT'
        })
        if (sendRes.code !== 1) {
            ElMessage.error(sendRes.msg || '验证码发送失败')
            return
        }

        countdown.value = 60
        if (timer) clearInterval(timer)
        timer = setInterval(() => {
            if (countdown.value > 1) {
                countdown.value--
            } else {
                countdown.value = 0
                clearInterval(timer)
                timer = null
            }
        }, 1000)

        ElMessage.success('验证码已发送，请查收邮箱')
    } catch (error) {
        handleApiError(error, '验证码发送失败')
    } finally {
        sendingCode.value = false
    }
}

const confirmBind = async () => {
    if (bindingSubmit.value) return
    try {
        await bindFormRef.value.validate()
        bindingSubmit.value = true
        const email = bindForm.account.trim()
        const code = bindForm.code.trim()
        const res = await axios.post('/verify-code', {
            account: email,
            code
        })
        if (res.code !== 1) {
            ElMessage.error(res.msg || '验证码校验失败')
            return
        }
        const bindRes = await axios.post('/user/bind', {
            account: email,
            chatNumber: chatNumber.value,
            code,
            bindToken: res.data?.bindToken || ''
        })
        if (bindRes.code !== 1) {
            ElMessage.error(bindRes.msg || '绑定失败')
            return
        }
        form.email = email
        ElMessage.success('邮箱绑定成功')
        bindDialog.visible = false
    } catch (error) {
        if (error && typeof error === 'object' && !error.account && !error.code) {
            handleApiError(error, '绑定失败')
        }
    } finally {
        bindingSubmit.value = false
    }
}

const canSendCode = computed(() => {
    return Boolean(bindForm.account && !countdown.value && EMAIL_REGEX.test(bindForm.account.trim()))
})

const handleCoverUpdated = (newCoverUrl) => {
    form.coverUrl = newCoverUrl || ''
    userStore.updateCover(newCoverUrl || '')
}

const handleAvatarPresetUpdated = (newAvatarUrl) => {
    form.imageUrl = newAvatarUrl
    form.tempAvatar = newAvatarUrl
    userStore.updateAvatar(newAvatarUrl)
}

const handleLocalAvatarFile = (file) => {
    const reader = new FileReader()
    reader.onload = (evt) => {
        selectedImage.value = evt.target.result
        showCropper.value = true
    }
    reader.readAsDataURL(file)
}

const handleCropComplete = async (blob) => {
    try {
        const formData = new FormData()
        formData.append('image', blob, `avatar_${Date.now()}.png`)
        const { data: uploadData } = await uploadImage(formData)
        await updateAvatar(chatNumber.value, uploadData)
        form.tempAvatar = uploadData
        form.imageUrl = uploadData
        userStore.updateAvatar(uploadData)
        ElMessage.success('头像上传成功')
    } catch (error) {
        handleApiError(error, '头像上传失败')
    }
}

const updateBioCount = () => {
    if (form.bio && form.bio.length > 100) {
        form.bio = form.bio.slice(0, 100)
    }
}

const submitForm = async () => {
    try {
        await formRef.value.validate()
        const regionStr = Array.isArray(form.region) ? form.region.join('/') : ''
        const payload = {
            chatNumber: chatNumber.value,
            nickname: form.nickname.trim(),
            avatarUrl: form.tempAvatar || form.imageUrl,
            gender: form.gender === 'male' || form.gender === 'female' ? form.gender : null,
            briefing: form.bio,
            district: regionStr,
            birthday: form.birthday || null,
            community: form.community,
            address: form.address
        }

        const res = await axios.put('/user/update', payload)
        if (res?.code !== 1) {
            ElMessage.error(res?.msg || '保存失败')
            return
        }
        ElMessage.success('资料保存成功')
        userStore.updateProfile({
            nickname: payload.nickname,
            avatarUrl: payload.avatarUrl,
            briefing: payload.briefing
        })
        router.push({
            name: 'UserProfile',
            params: { chatNumber: chatNumber.value }
        })
    } catch (error) {
        if (error && !error.nickname && !error.bio) {
            handleApiError(error, '保存失败')
        }
    }
}

const cancelEdit = () => {
    router.push({ name: 'UserProfile', params: { chatNumber: chatNumber.value } })
}

const handleApiError = (error, defaultMsg) => {
    console.error('API Error:', error)
    if (error?.isAxiosError || error?.message === 'NOT_LOGIN') return
    const message = error?.response?.data?.msg || error?.response?.data?.message || defaultMsg
    ElMessage.error(message)
}
</script>

<style scoped>
.edit-profile {
    height: auto;
    display: flex;
    flex-direction: column;
}

.card-container {
    margin-top: 10px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: auto;
}

.box-card {
    width: 100%;
    max-width: 780px;
    overflow: hidden;
    border-radius: 8px;
    padding: 8px;
    border: 1px solid var(--zl-border);
}

.bio-field {
    width: 100%;
}

.bio-count {
    margin: 4px 0 0;
    text-align: right;
    color: #8c939d;
    font-size: 12px;
    line-height: 1.4;
}

.avatar-uploader {
    width: 88px;
    height: 88px;
    border: 1px dashed #ccc;
    border-radius: 50%;
    display: flex;
    justify-content: center;
    align-items: center;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    flex-shrink: 0;
    transition: border-color 0.3s ease;
}

.media-edit-row {
    display: flex;
    align-items: center;
    gap: 16px;
}

.media-edit-meta {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 6px;
}

.media-edit-tip {
    margin: 0;
    font-size: 12px;
    line-height: 1.5;
    color: var(--zl-text-muted);
}

.cover-edit-field {
    width: 100%;
    max-width: 420px;
}

.cover-preview-box {
    position: relative;
    width: 100%;
    aspect-ratio: 16 / 5;
    border-radius: 8px;
    overflow: hidden;
    border: 1px solid var(--zl-border);
    cursor: pointer;
    background: var(--zl-bg-subtle);
}

.cover-preview-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    display: block;
}

.cover-preview-mask {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(15, 23, 42, 0.42);
    color: #ffffff;
    font-size: 13px;
    font-weight: 600;
    opacity: 0;
    transition: opacity 0.18s ease;
}

.cover-preview-box:hover .cover-preview-mask {
    opacity: 1;
}

.cover-edit-actions {
    margin-top: 8px;
    display: flex;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;
}

.avatar-uploader:hover {
    border-color: #409eff;
}

.avatar-uploader .avatar {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.avatar-uploader .avatar-placeholder {
    text-align: center;
    color: #ccc;
}

.avatar-uploader:hover::after {
    content: "点击更换头像";
    position: absolute;
    background: rgba(0, 0, 0, 0.6);
    color: white;
    padding: 4px 8px;
    font-size: 12px;
    border-radius: 4px;
}

.avatar-uploader .avatar-placeholder .el-icon {
    font-size: 36px;
}
</style>