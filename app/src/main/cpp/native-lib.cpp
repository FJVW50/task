#include <jni.h>
#include <string>
#include <android/bitmap.h>
#include <cmath>
#include <algorithm>
#include <vector>
#include <cstring>

// 快速模糊算法（针对小半径优化）
static void fastBlur(uint32_t* pixels, int width, int height, int radius) {
    if (radius < 1) return;
    
    int w = width;
    int h = height;
    int wm = w - 1;
    int hm = h - 1;
    int wh = w * h;
    int div = radius + radius + 1;
    
    std::vector<int> r(wh);
    std::vector<int> g(wh);
    std::vector<int> b(wh);
    std::vector<int> a(wh);
    
    // 分离ARGB通道
    for (int i = 0; i < wh; i++) {
        uint32_t color = pixels[i];
        a[i] = (color >> 24) & 0xFF;
        r[i] = (color >> 16) & 0xFF;
        g[i] = (color >> 8) & 0xFF;
        b[i] = color & 0xFF;
    }
    
    // 水平方向模糊
    for (int y = 0; y < h; y++) {
        int sum_r = 0, sum_g = 0, sum_b = 0, sum_a = 0;
        
        // 初始化滑动窗口
        for (int i = -radius; i <= radius; i++) {
            int x = std::max(0, std::min(i, wm));
            int index = y * w + x;
            sum_r += r[index];
            sum_g += g[index];
            sum_b += b[index];
            sum_a += a[index];
        }
        
        for (int x = 0; x < w; x++) {
            int index = y * w + x;
            
            // 对于小半径，使用浮点运算避免整数除法误差
            if (radius <= 5) {
                float div_f = div;
                r[index] = (int)((float)sum_r / div_f + 0.5f);
                g[index] = (int)((float)sum_g / div_f + 0.5f);
                b[index] = (int)((float)sum_b / div_f + 0.5f);
                a[index] = (int)((float)sum_a / div_f + 0.5f);
            } else {
                r[index] = sum_r / div;
                g[index] = sum_g / div;
                b[index] = sum_b / div;
                a[index] = sum_a / div;
            }
            
            // 滑动窗口
            int left_x = x - radius;
            int left_index = y * w + std::max(0, left_x);
            sum_r -= r[left_index];
            sum_g -= g[left_index];
            sum_b -= b[left_index];
            sum_a -= a[left_index];
            
            int right_x = x + radius + 1;
            int right_index = y * w + std::min(right_x, wm);
            sum_r += r[right_index];
            sum_g += g[right_index];
            sum_b += b[right_index];
            sum_a += a[right_index];
        }
    }
    
    // 垂直方向模糊
    for (int x = 0; x < w; x++) {
        int sum_r = 0, sum_g = 0, sum_b = 0, sum_a = 0;
        
        for (int i = -radius; i <= radius; i++) {
            int y = std::max(0, std::min(i, hm));
            int index = y * w + x;
            sum_r += r[index];
            sum_g += g[index];
            sum_b += b[index];
            sum_a += a[index];
        }
        
        for (int y = 0; y < h; y++) {
            int index = y * w + x;
            
            // 对于小半径，使用浮点运算
            if (radius <= 5) {
                float div_f = div;
                pixels[index] = (uint32_t)(
                    (((int)((float)sum_a / div_f + 0.5f)) << 24) |
                    (((int)((float)sum_r / div_f + 0.5f)) << 16) |
                    (((int)((float)sum_g / div_f + 0.5f)) << 8) |
                    ((int)((float)sum_b / div_f + 0.5f))
                );
            } else {
                pixels[index] = (uint32_t)(
                    ((sum_a / div) << 24) |
                    ((sum_r / div) << 16) |
                    ((sum_g / div) << 8) |
                    (sum_b / div)
                );
            }
            
            int top_y = y - radius;
            int top_index = std::max(0, top_y) * w + x;
            sum_r -= r[top_index];
            sum_g -= g[top_index];
            sum_b -= b[top_index];
            sum_a -= a[top_index];
            
            int bottom_y = y + radius + 1;
            int bottom_index = std::min(bottom_y, hm) * w + x;
            sum_r += r[bottom_index];
            sum_g += g[bottom_index];
            sum_b += b[bottom_index];
            sum_a += a[bottom_index];
        }
    }
}

// 轻量级模糊（专门为半径1-5优化）
static void lightBlur(uint32_t* pixels, int width, int height, int radius) {
    int w = width;
    int h = height;
    int wh = w * h;
    
    std::vector<uint32_t> temp(wh);
    memcpy(temp.data(), pixels, wh * sizeof(uint32_t));
    
    // 使用简单的3x3卷积核
    int kernelSize = radius * 2 + 1;
    
    for (int y = 0; y < h; y++) {
        for (int x = 0; x < w; x++) {
            float sum_r = 0, sum_g = 0, sum_b = 0, sum_a = 0;
            int count = 0;
            
            for (int ky = -radius; ky <= radius; ky++) {
                for (int kx = -radius; kx <= radius; kx++) {
                    int ny = y + ky;
                    int nx = x + kx;
                    
                    if (ny >= 0 && ny < h && nx >= 0 && nx < w) {
                        uint32_t color = temp[ny * w + nx];
                        sum_a += (color >> 24) & 0xFF;
                        sum_r += (color >> 16) & 0xFF;
                        sum_g += (color >> 8) & 0xFF;
                        sum_b += color & 0xFF;
                        count++;
                    }
                }
            }
            
            if (count > 0) {
                uint32_t newColor = (
                    ((uint32_t)(sum_a / count) << 24) |
                    ((uint32_t)(sum_r / count) << 16) |
                    ((uint32_t)(sum_g / count) << 8) |
                    (uint32_t)(sum_b / count)
                );
                pixels[y * w + x] = newColor;
            }
        }
    }
}

// 优化的高斯模糊权重计算
static float gaussianWeight(float x, float sigma) {
    return expf(-(x * x) / (2 * sigma * sigma));
}

// 高斯模糊（针对小半径的高质量模糊）
static void gaussianBlur(uint32_t* pixels, int width, int height, int radius) {
    if (radius < 1) return;
    
    float sigma = radius / 2.0f;
    int kernelSize = radius * 2 + 1;
    std::vector<float> kernel(kernelSize);
    float sum = 0;
    
    // 计算高斯核
    for (int i = 0; i < kernelSize; i++) {
        int x = i - radius;
        kernel[i] = gaussianWeight(x, sigma);
        sum += kernel[i];
    }
    
    // 归一化
    for (int i = 0; i < kernelSize; i++) {
        kernel[i] /= sum;
    }
    
    int w = width;
    int h = height;
    int wh = w * h;
    
    std::vector<uint32_t> temp(wh);
    memcpy(temp.data(), pixels, wh * sizeof(uint32_t));
    
    // 水平方向
    for (int y = 0; y < h; y++) {
        for (int x = 0; x < w; x++) {
            float sum_r = 0, sum_g = 0, sum_b = 0, sum_a = 0;
            
            for (int i = -radius; i <= radius; i++) {
                int nx = x + i;
                if (nx >= 0 && nx < w) {
                    uint32_t color = temp[y * w + nx];
                    float weight = kernel[i + radius];
                    sum_a += ((color >> 24) & 0xFF) * weight;
                    sum_r += ((color >> 16) & 0xFF) * weight;
                    sum_g += ((color >> 8) & 0xFF) * weight;
                    sum_b += (color & 0xFF) * weight;
                }
            }
            
            pixels[y * w + x] = (
                ((uint32_t)(sum_a + 0.5f) << 24) |
                ((uint32_t)(sum_r + 0.5f) << 16) |
                ((uint32_t)(sum_g + 0.5f) << 8) |
                (uint32_t)(sum_b + 0.5f)
            );
        }
    }
    
    // 垂直方向
    memcpy(temp.data(), pixels, wh * sizeof(uint32_t));
    for (int x = 0; x < w; x++) {
        for (int y = 0; y < h; y++) {
            float sum_r = 0, sum_g = 0, sum_b = 0, sum_a = 0;
            
            for (int i = -radius; i <= radius; i++) {
                int ny = y + i;
                if (ny >= 0 && ny < h) {
                    uint32_t color = temp[ny * w + x];
                    float weight = kernel[i + radius];
                    sum_a += ((color >> 24) & 0xFF) * weight;
                    sum_r += ((color >> 16) & 0xFF) * weight;
                    sum_g += ((color >> 8) & 0xFF) * weight;
                    sum_b += (color & 0xFF) * weight;
                }
            }
            
            pixels[y * w + x] = (
                ((uint32_t)(sum_a + 0.5f) << 24) |
                ((uint32_t)(sum_r + 0.5f) << 16) |
                ((uint32_t)(sum_g + 0.5f) << 8) |
                (uint32_t)(sum_b + 0.5f)
            );
        }
    }
}

// 主模糊函数 - 根据半径选择最佳算法
static void applyOptimalBlur(uint32_t* pixels, int width, int height, int radius) {
    if (radius <= 0) return;
    
    if (radius <= 2) {
        lightBlur(pixels, width, height, radius);
    } else if (radius <= 5) {
        gaussianBlur(pixels, width, height, radius);
    } else {
        fastBlur(pixels, width, height, radius);
    }
}

// 双线性插值缩放
static void resizeBilinear(uint32_t* src, int srcW, int srcH, 
                           uint32_t* dst, int dstW, int dstH) {
    float scaleX = (float)srcW / dstW;
    float scaleY = (float)srcH / dstH;
    
    for (int y = 0; y < dstH; y++) {
        for (int x = 0; x < dstW; x++) {
            float srcX = x * scaleX;
            float srcY = y * scaleY;
            
            int x1 = (int)srcX;
            int y1 = (int)srcY;
            int x2 = std::min(x1 + 1, srcW - 1);
            int y2 = std::min(y1 + 1, srcH - 1);
            
            float dx = srcX - x1;
            float dy = srcY - y1;
            
            uint32_t c11 = src[y1 * srcW + x1];
            uint32_t c12 = src[y1 * srcW + x2];
            uint32_t c21 = src[y2 * srcW + x1];
            uint32_t c22 = src[y2 * srcW + x2];
            
            float a11 = (c11 >> 24) & 0xFF;
            float r11 = (c11 >> 16) & 0xFF;
            float g11 = (c11 >> 8) & 0xFF;
            float b11 = c11 & 0xFF;
            
            float a12 = (c12 >> 24) & 0xFF;
            float r12 = (c12 >> 16) & 0xFF;
            float g12 = (c12 >> 8) & 0xFF;
            float b12 = c12 & 0xFF;
            
            float a21 = (c21 >> 24) & 0xFF;
            float r21 = (c21 >> 16) & 0xFF;
            float g21 = (c21 >> 8) & 0xFF;
            float b21 = c21 & 0xFF;
            
            float a22 = (c22 >> 24) & 0xFF;
            float r22 = (c22 >> 16) & 0xFF;
            float g22 = (c22 >> 8) & 0xFF;
            float b22 = c22 & 0xFF;
            
            float a = a11 * (1-dx) * (1-dy) + a12 * dx * (1-dy) + 
                      a21 * (1-dx) * dy + a22 * dx * dy;
            float r = r11 * (1-dx) * (1-dy) + r12 * dx * (1-dy) + 
                      r21 * (1-dx) * dy + r22 * dx * dy;
            float g = g11 * (1-dx) * (1-dy) + g12 * dx * (1-dy) + 
                      g21 * (1-dx) * dy + g22 * dx * dy;
            float b = b11 * (1-dx) * (1-dy) + b12 * dx * (1-dy) + 
                      b21 * (1-dx) * dy + b22 * dx * dy;
            
            dst[y * dstW + x] = ((uint32_t)(a + 0.5f) << 24) |
                                ((uint32_t)(r + 0.5f) << 16) |
                                ((uint32_t)(g + 0.5f) << 8) |
                                (uint32_t)(b + 0.5f);
        }
    }
}

// 计算动态降采样因子
static int calculateDownscaleFactor(int radius) {
    if (radius <= 5) return 1;
    if (radius <= 15) return 2;
    if (radius <= 30) return 3;
    return 4;
}

extern "C" {

JNIEXPORT jstring JNICALL
Java_com_example_mynative_ko_MainActivity_stringFromJNI(
        JNIEnv* env,
        jobject /* this */) {
    std::string hello = "Hello from C++";
    return env->NewStringUTF(hello.c_str());
}

JNIEXPORT void JNICALL
Java_com_example_mynative_ko_MainActivity_applyBlur(
        JNIEnv* env,
        jobject /* this */,
        jobject bitmap,
        jint radius) {
    
    AndroidBitmapInfo info;
    void* pixels;
    
    int ret = AndroidBitmap_getInfo(env, bitmap, &info);
    if (ret != ANDROID_BITMAP_RESULT_SUCCESS) {
        return;
    }
    
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        return;
    }
    
    ret = AndroidBitmap_lockPixels(env, bitmap, &pixels);
    if (ret != ANDROID_BITMAP_RESULT_SUCCESS) {
        return;
    }
    
    uint32_t* originalPixels = (uint32_t*)pixels;
    
    int downscaleFactor = calculateDownscaleFactor(radius);
    
    if (downscaleFactor > 1 && radius > 10) {
        int smallWidth = info.width / downscaleFactor;
        int smallHeight = info.height / downscaleFactor;
        
        smallWidth = std::max(smallWidth, 1);
        smallHeight = std::max(smallHeight, 1);
        
        std::vector<uint32_t> smallPixels(smallWidth * smallHeight);
        std::vector<uint32_t> tempPixels(info.width * info.height);
        
        memcpy(tempPixels.data(), originalPixels, info.width * info.height * sizeof(uint32_t));
        
        resizeBilinear(tempPixels.data(), info.width, info.height, 
                       smallPixels.data(), smallWidth, smallHeight);
        
        int adjustedRadius = radius / downscaleFactor;
        applyOptimalBlur(smallPixels.data(), smallWidth, smallHeight, adjustedRadius);
        
        resizeBilinear(smallPixels.data(), smallWidth, smallHeight,
                       originalPixels, info.width, info.height);
    } else {
        applyOptimalBlur(originalPixels, info.width, info.height, radius);
    }
    
    AndroidBitmap_unlockPixels(env, bitmap);
}

}
