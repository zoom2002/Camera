# 后期代码优化思路

## 1. 架构与模式优化

### 当前问题
*   **耦合度高**：`MainActivity` 承担了过多的职责，既负责 CameraX 的初始化与生命周期管理，又负责 UI 交互（按钮点击、动画），还包含了文件保存逻辑。这使得 Activity 变得臃肿。
*   **回调嵌套**：CameraX 的回调（如 `OnImageSavedCallback`）和线程切换代码（`ContextCompat.getMainExecutor`）直接嵌套在业务逻辑中，降低了代码的可读性。

### 优化方案
*   **MVVM 架构**：
    *   **ViewModel**：管理相机状态（预览/拍摄/录制中）、计时器逻辑以及媒体文件的元数据。
    *   **Repository**：封装 `MediaDao` 和文件系统操作，将“保存文件”和“写入数据库”合并为一个原子操作，对上层屏蔽细节。
*   **CameraManager 封装**：
    *   将 CameraX 的配置、绑定、拍摄、录制逻辑抽取到一个独立的 `CameraManager` 类中。Activity 只需调用 `cameraManager.takePhoto()` 等简单接口。

## 2. 性能与体验优化

### 当前问题
*   **冷启动延迟**：每次打开应用都需要重新初始化 CameraX 实例，可能会有短暂的黑屏或延迟。
*   **大图加载**：`ViewMediaActivity` 直接加载全分辨率大图，如果图片分辨率极高，可能会导致 OOM 或加载缓慢。

### 优化方案
*   **相机预热**：在应用启动页或 Application 中提前初始化 `ProcessCameraProvider`，减少进入主页时的等待时间。
*   **大图采样与分片加载**：
    *   使用 `SubsamplingScaleImageView` 等库替换普通的 `ImageView`，支持超大图的局部高清加载和手势缩放。
    *   在 Glide 中配置 `override` 大小，避免将远超屏幕分辨率的位图加载到内存中。

## 3. 数据库与存储优化

### 当前问题
*   **主线程查询**：`GalleryActivity` 在 `onCreate` 中直接调用 `mediaDao.getAllMedia()`，这是在主线程进行数据库 IO。当媒体文件数量达到数百上千时，会阻塞 UI 线程导致掉帧或 ANR。

### 优化方案
*   **Room + 异步查询**：
    *   使用 Jetpack Room 替换原生 `SQLiteOpenHelper`。
    *   配合 `RxJava`，将数据库查询放入 IO 线程，并使用 `LiveData`/`StateFlow` 观察数据变化，自动更新 UI。
*   **分页加载**：
    *   引入 Paging 3 库，实现相册列表的分页懒加载，只加载用户当前可视范围内的媒体元数据，大幅降低内存占用。
