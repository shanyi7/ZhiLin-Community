<template>
    <div class="avatar-cropper-container">
        <el-dialog title="头像裁剪" :model-value="dialogVisibleCropper" width="800px" @closed="handleClose">
            <div class="cropper-wrapper">
                <div class="main-content">
                    <!-- 左侧裁剪区 -->
                    <div class="crop-section">
                        <div class="canvas-container">
                            <canvas ref="canvas" @mousedown="startDrag" @mousemove="doDrag" @mouseup="endDrag"
                                @wheel="handleWheel"></canvas>
                            <div class="crop-overlay"></div>
                        </div>
                    </div>

                    <!-- 右侧预览区 -->
                    <div class="preview-section">
                        <div class="preview-header">预览效果</div>
                        <div class="preview-wrapper">
                            <div class="preview-frame">
                                <canvas ref="previewCanvas"></canvas>
                            </div>
                        </div>
                        <div class="preview-footer">
                            <span>尺寸：{{ cropSize }}×{{ cropSize }}像素</span>
                        </div>
                    </div>
                </div>

                <!-- 底部控制栏 -->
                <div class="control-bar">
                    <div class="left-controls">
                        <el-upload action="#" :show-file-list="false" :before-upload="handleFile">
                            <el-button type="primary" size="small">选择图片</el-button>
                        </el-upload>
                        <el-button size="small" @click="rotate(-90)">↺ 左旋转</el-button>
                        <el-button size="small" @click="rotate(90)">↻ 右旋转</el-button>
                    </div>
                    <div class="right-controls">
                        <el-button type="success" size="small" @click="confirm">确认裁剪</el-button>
                    </div>
                </div>
            </div>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import { ElMessage } from "element-plus";

const props = defineProps({
    dialogVisibleCropper: Boolean,
    initialImage: String
})
const emit = defineEmits(['update:dialogVisibleCropper', 'cropped'])

// Canvas 引用
const canvas = ref(null)
const previewCanvas = ref(null)

// 状态管理
const image = ref(null)
const scale = ref(1)
const rotation = ref(0)
const position = ref({ x: 0, y: 0 })
const isDragging = ref(false)
const startPos = ref({ x: 0, y: 0 })
const cropSize = 350

// 初始化 Canvas
const initCanvas = () => {
    const ctx = canvas.value.getContext('2d')
    ctx.imageSmoothingEnabled = true
}

watch(() => props.initialImage, (newVal) => {
    if (newVal) {
        loadImage(newVal)
    }
})

// 图片处理
const handleFile = file => {
    const reader = new FileReader()
    reader.onload = e => loadImage(e.target.result)
    reader.readAsDataURL(file)
    return false
}

const loadImage = url => {
    const img = new Image()
    img.onload = () => {
        image.value = img
        resetTransform()
        draw()
    }
    img.src = url
}

// 变换操作
const resetTransform = () => {
    scale.value = 1
    rotation.value = 0
    position.value = { x: 0, y: 0 }
}

const rotate = angle => {
    rotation.value += angle
    draw()
}

// 绘制逻辑
const draw = () => {
    if (!image.value) return

    const ctx = canvas.value.getContext('2d')
    ctx.clearRect(0, 0, canvas.value.width, canvas.value.height)

    // 使用变换矩阵绘制
    ctx.save()
    ctx.setTransform(1, 0, 0, 1, 0, 0)
    ctx.translate(
        position.value.x + canvas.value.width / 2,
        position.value.y + canvas.value.height / 2
    )
    ctx.rotate(rotation.value * Math.PI / 180)
    ctx.scale(scale.value, scale.value)
    ctx.drawImage(
        image.value,
        -image.value.width / 2,
        -image.value.height / 2
    )
    ctx.restore()

    updatePreview() // 确保每次绘制后更新预览
}

// 预览更新
const updatePreview = () => {
    const sourceCtx = canvas.value.getContext('2d')
    const destCtx = previewCanvas.value.getContext('2d')

    const cropData = sourceCtx.getImageData(
        canvas.value.width / 2 - cropSize / 2,
        canvas.value.height / 2 - cropSize / 2,
        cropSize,
        cropSize
    )

    previewCanvas.value.width = cropSize
    previewCanvas.value.height = cropSize
    destCtx.putImageData(cropData, 0, 0)
}

// 交互事件
const startDrag = e => {
    isDragging.value = true
    startPos.value = {
        x: e.clientX - position.value.x,
        y: e.clientY - position.value.y
    }
}

const doDrag = e => {
    if (!isDragging.value) return
    position.value = {
        x: e.clientX - startPos.value.x,
        y: e.clientY - startPos.value.y
    }
    draw()
}

const endDrag = () => isDragging.value = false

const handleWheel = e => {
    e.preventDefault()
    const delta = e.deltaY > 0 ? 0.9 : 1.1
    scale.value = Math.min(Math.max(scale.value * delta, 0.5), 3)
    draw()
}

// 确认裁剪
const confirm = () => {
    if (!previewCanvas.value) {
        console.error("预览 Canvas 未初始化")
        return
    }

    previewCanvas.value.toBlob(blob => {
        if (!blob) {
            ElMessage.error("生成图片失败，请重试")
            return
        }
        emit('confirm', blob)
        emit('update:dialogVisibleCropper', false)
    }, 'image/png', 0.92) // 添加质量参数
}

// 关闭处理
const handleClose = () => {
    image.value = null
    // selectedImage.value = null
    // fileInput.value.value = ''
    emit('update:dialogVisibleCropper', false)
}

// 响应式调整
watch(() => props.dialogVisibleCropper, visible => {
    if (visible) {
        nextTick(() => {
            canvas.value.width = 500
            canvas.value.height = 400
            previewCanvas.value.width = cropSize
            previewCanvas.value.height = cropSize
            initCanvas()
        })
    }
})
</script>

<style scoped>
.avatar-cropper-container {
    --primary-color: #409eff;
    --border-color: #dcdfe6;
}

.cropper-wrapper {
    height: 500px;
    display: flex;
    flex-direction: column;
}

.main-content {
    flex: 1;
    display: flex;
    gap: 20px;
    min-height: 0;
}

/* 左侧裁剪区 */
.crop-section {
    flex: 1;
    display: flex;
    align-items: center;
    padding-right: 20px;
    border-right: 1px solid var(--border-color);
}

.canvas-container {
    position: relative;
    width: 100%;
    height: 400px;
    background: #f8f9fa;
    border-radius: 6px;
    overflow: hidden;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.crop-overlay {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    width: 350px;
    height: 350px;
    border: 2px solid var(--primary-color);
    box-shadow: 0 0 0 9999px rgba(0, 0, 0, 0.3);
    pointer-events: none;
}

/* 右侧预览区 */
.preview-section {
    width: 260px;
    display: flex;
    flex-direction: column;
}

.preview-header {
    padding: 8px 0;
    color: #606266;
    font-weight: 500;
    border-bottom: 1px solid var(--border-color);
}

.preview-wrapper {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
}

.preview-frame {
    width: 200px;
    height: 200px;
    border-radius: 50%;
    border: 2px solid #409eff;
    background-color: #fff;
    overflow: hidden;
}

.preview-frame canvas {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.preview-footer {
    padding: 12px 0;
    text-align: center;
    color: #909399;
    font-size: 12px;
    border-top: 1px solid var(--border-color);
}

/* 底部控制栏 */
.control-bar {
    margin-top: auto;
    padding: 16px 0;
    border-top: 1px solid var(--border-color);
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.left-controls {
    display: flex;
    gap: 8px;
    align-items: center;
}

@keyframes border-glow {
    0% {
        opacity: 0.8;
    }

    50% {
        opacity: 0.4;
    }

    100% {
        opacity: 0.8;
    }
}

/* 响应式调整 */
@media (max-width: 768px) {
    .main-content {
        flex-direction: column;
    }

    .crop-section {
        border-right: none;
        border-bottom: 1px solid var(--border-color);
        padding-right: 0;
        padding-bottom: 20px;
    }

    .preview-section {
        width: auto;
    }

    .canvas-container {
        height: 300px;
    }
}
</style>