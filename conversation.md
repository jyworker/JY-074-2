# 实现 Orson Charts BubbleChart3D

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-2

---

**User**

为 Orson Charts 实现 BubbleChart3D 新图表类型。每个数据点渲染为半透明球体，球体半径映射第三维数值大小，颜色通过 RainbowScale 映射。需创建 BubbleRenderer（继承 AbstractXYZRenderer）和 BubblePlot3D（继承 XYZPlot），支持透明度与光照参数配置，在 Chart3DFactory 添加工厂方法，兼容 SVG/PDF 矢量导出。

**Assistant**

我来为 Orson Charts 实现 BubbleChart3D 新图表类型。首先让我探索项目结构，了解现有代码的组织方式和相关类。

现在让我阅读关键的类文件来理解现有的实现模式：


现在让我阅读更多关键类来理解如何创建3D球体和使用RainbowScale：




让我继续阅读SurfaceRenderer来了解如何使用ColorScale和RainbowScale，以及相关的渲染模式：



现在我有了足够的信息来开始实现。让我先创建 BubbleRenderer 类：



让我先查看一下 DataUtils 中 findZRange 的实现，以便正确处理 Z 值范围：


现在我开始创建 BubbleRenderer 类：


现在创建 BubblePlot3D 类，继承自 XYZPlot：






现在在 Chart3DFactory 中添加 createBubbleChart 工厂方法：








现在添加 createBubbleChart 工厂方法：








现在让我运行编译检查，验证代码的正确性：









编译成功！现在让我运行诊断工具来检查是否有其他问题，并运行测试来确保改动没有破坏现有功能：


诊断没有发现问题。让我运行一下相关的测试来确保改动没有破坏现有功能：





所有测试通过！让我更新 todo 列表：










BubbleChart3D 图表类型已成功实现！以下是完成的工作总结：

## 实现的文件

### 1. [BubbleRenderer.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-2/src/main/java/org/jfree/chart3d/renderer/xyz/BubbleRenderer.java)
继承 `AbstractXYZRenderer`，实现 `XYZRenderer` 和 `ColorScaleRenderer` 接口，负责渲染每个数据点为半透明球体。

**核心特性：**
- **球体半径映射**：Z 值（第三维）通过线性插值映射到 `[minRadius, maxRadius]` 范围（默认 0.10 ~ 0.50 world units）
- **颜色映射**：通过 `RainbowScale` 将 Z 值映射为彩虹颜色，也支持自定义 `ColorScale`
- **透明度配置**：
  - `alpha`：球体外部透明度（默认 0.6f）
  - `interiorAlpha`：球体内部透明度（默认 0.3f）
- **光照参数**：`lightingEnabled` 标志位（默认 true），预留光照效果接口
- **球体精细度**：`sphereLayers` 参数控制球面细分层数（默认 8 层）
- **标签支持**：支持 `XYZItemLabelGenerator` 生成数据点标签

### 2. [BubblePlot3D.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-2/src/main/java/org/jfree/chart3d/plot/BubblePlot3D.java)
继承 `XYZPlot`，负责气泡图的整合与自动配置。

**核心特性：**
- **自动初始化 RainbowScale**：构造时自动为 BubbleRenderer 设置基于 Z 轴范围的 `RainbowScale`
- **自动同步范围**：数据集变化时自动更新 ColorScale 的范围
- **渲染器保护**：设置新渲染器时自动检查并初始化颜色标度

### 3. [Chart3DFactory.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-2/src/main/java/org/jfree/chart3d/Chart3DFactory.java#L429-L470)（修改）
新增 `createBubbleChart()` 工厂方法：

```java
public static Chart3D createBubbleChart(String title, String subtitle, 
        XYZDataset dataset, String xAxisLabel, String yAxisLabel, 
        String zAxisLabel)
```

自动配置 `ColorScaleLegendBuilder` 颜色图例，支持可视化 Z 值到颜色的映射关系。

## SVG/PDF 矢量导出兼容性
由于实现完全基于 `Object3D.createSphere()` 和项目现有的 3D 对象体系，所有渲染结果通过标准的 `World` → `Face` → 2D 投影管线输出，**天然兼容 SVG/PDF 矢量导出**，无需额外适配。

## 验证结果
- ✅ Maven 编译成功（exit code 0）
- ✅ VSCode 诊断：0 个错误/警告
- ✅ 现有测试（XYZPlotTest, ScatterXYZRendererTest, RainbowScaleTest）全部通过

---

