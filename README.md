# 拍摄器 (Camera)

这是一个基于 Android CameraX 开发的拍摄应用，支持拍照、录像、翻转镜头、本地画廊查看以及媒体文件管理等核心功能。

## 功能特性

1.  **拍摄功能 (MainActivity)**
    *   **全屏预览**：使用 CameraX `PreviewView` 实现高清、低延迟的相机预览。
    *   **模式切换**：支持 **拍照 (Photo)** 和 **录像 (Video)** 两种模式，底部单选框无缝切换。
    *   **录制计时**：录像模式下，屏幕上方实时显示录制时长 (MM:SS)。
    *   **翻转镜头**：一键切换前置/后置摄像头。
    *   **动态缩略图**：左下角实时显示最新拍摄的照片或视频第一帧，无记录时显示默认图标。

2.  **画廊管理 (GalleryActivity)**
    *   **分类展示**：将媒体文件自动分类为 **Images** (图片) 和 **Videos** (视频) 两个区域展示。
    *   **网格布局**：使用 `GridLayoutManager` 实现整齐的三列网格视图。
    *   **视频标识**：视频文件缩略图上自动叠加播放图标，易于区分。

3.  **媒体查看 (ViewMediaActivity)**
    *   **大图浏览**：全屏查看高清照片。
    *   **视频播放**：内置视频播放器，支持播放/暂停进度控制。
    *   **信息展示**：左上角显示拍摄/录制的具体时间戳。
    *   **文件管理**：提供删除功能，确认后可同时从本地存储和数据库中移除文件。

4.  **数据存储**
    *   **私有存储**：媒体文件保存在应用私有目录 (`Android/data/...`)，无需额外申请敏感存储权限，卸载即删。
    *   **数据库索引**：使用 `SQLite` 记录文件元数据（路径、类型、时间），大幅提高列表加载速度。

## 代码结构

```
com.example.camera
├── adapter             // 适配器层
│   └── MediaAdapter.java        // 画廊列表适配器，负责加载缩略图和点击事件
├── db                  // 数据库层
│   ├── MediaDatabaseHelper.java // SQLite 数据库创建与升级
│   └── MediaDao.java            // 数据库访问对象，封装增删查逻辑
├── model               // 实体层
│   └── MediaItem.java           // 媒体实体类 (ID, 路径, 类型, 时间戳)
├── ui                  // 界面层
│   ├── MainActivity.java        // 拍摄主页 (CameraX 核心逻辑)
│   ├── GalleryActivity.java     // 画廊页面 (列表展示)
│   └── ViewMediaActivity.java   // 详情查看页 (图片/视频预览)
```

## 设计思路

### 1. 界面 UI 设计

#### 1.1 拍摄主页 (`MainActivity`)
*   **布局策略**：使用 `ConstraintLayout` 作为根布局。
    *   `PreviewView` 铺满全屏作为底层背景。
    *   操作控件（快门按钮、模式切换、相册入口）浮动在底部。
    *   功能控件（翻转按钮、计时器）浮动在顶部或特定位置。
*   **交互优化**：
    *   **防抖动**：录制计时器仅在录制开始后显示，避免遮挡视线。
    *   **状态反馈**：快门按钮文案根据模式变化 ("Shoot" vs "Record")，录制中变为 "Stop"。
*   **activity_main.xml:**

![](E:\byteDanceHomeWork\secondHomeWork_Camera\assets\image-20251202220239185.png)

#### 1.2 自定义画廊 (`GalleryActivity`)
*   **双列表设计**：为了直观区分不同媒体类型，页面内嵌了两个 `RecyclerView`。
    *   外层使用 `NestedScrollView` 确保整体可以滑动。
    *   内层 `RecyclerView` 禁用自身滚动 (`setNestedScrollingEnabled(false)`)，避免滑动冲突，实现流畅的整体浏览体验。
*   **activity_gallery.xml:**

![](E:\byteDanceHomeWork\secondHomeWork_Camera\assets\image-20251202220125634.png)

### 2. 数据库设计
采用 `SQLite` 存储文件索引，避免每次启动扫描全盘文件，提升加载性能。

#### `media_table` 表结构
| 字段名 | 类型 | 说明 |
| :--- | :--- | :--- |
| `_id` | INTEGER | 主键，自增 |
| `path` | TEXT | 文件绝对路径 |
| `type` | INTEGER | 媒体类型 (0: 图片, 1: 视频) |
| `timestamp` | INTEGER | 拍摄/录制完成的时间戳 |

### 3. 核心技术点

#### 3.1 CameraX 集成
*   **生命周期绑定**：使用 `ProcessCameraProvider.bindToLifecycle` 将相机生命周期与 `Activity` 绑定，自动处理 `onPause`/`onResume` 时的相机释放与重连，杜绝内存泄漏和相机占用问题。
*   **用例组合**：
    *   `Preview`：提供取景画面。
    *   `ImageCapture`：负责高质量拍照。
    *   `VideoCapture` + `Recorder`：负责视频录制与音频采集。

#### 3.2 图片加载优化
*   **Glide 集成**：
    *   使用 `Glide` 加载本地文件路径。
    *   **视频缩略图**：Glide 能够自动识别视频路径并解码第一帧作为缩略图，无需手动抽取。

#### 3.3 权限管理
*   **动态权限申请**：启动时检测 `CAMERA` 和 `RECORD_AUDIO` 权限。

##  运行说明
1.  使用 Android Studio 打开项目。
2.  确保 `build.gradle` 中依赖下载完成。
3.  连接 Android 真机或模拟器。
4.  运行应用，并**授予相机和录音权限**。
