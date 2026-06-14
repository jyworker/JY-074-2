/* ===========================================================
 * Orson Charts : a 3D chart library for the Java(tm) platform
 * ===========================================================
 * 
 * (C)opyright 2013-present, by David Gilbert.  All rights reserved.
 * 
 * https://github.com/jfree/orson-charts
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * 
 * [Oracle and Java are registered trademarks of Oracle and/or its affiliates. 
 * Other names may be trademarks of their respective owners.]
 * 
 * If you do not wish to be bound by the terms of the GPL, an alternative
 * license is available to sponsors (higher tiers only) of the JFree projects.
 * For details, please see visit:
 *
 * https://github.com/sponsors/jfree
 * 
 */

package org.jfree.chart3d.renderer.xyz;

import java.awt.Color;
import java.io.Serializable;

import org.jfree.chart3d.axis.Axis3D;
import org.jfree.chart3d.data.Range;
import org.jfree.chart3d.data.xyz.XYZDataset;
import org.jfree.chart3d.data.xyz.XYZItemKey;
import org.jfree.chart3d.graphics3d.Dimension3D;
import org.jfree.chart3d.graphics3d.Object3D;
import org.jfree.chart3d.graphics3d.Offset3D;
import org.jfree.chart3d.graphics3d.World;
import org.jfree.chart3d.internal.Args;
import org.jfree.chart3d.internal.ObjectUtils;
import org.jfree.chart3d.plot.XYZPlot;
import org.jfree.chart3d.renderer.ColorScale;
import org.jfree.chart3d.renderer.ColorScaleRenderer;
import org.jfree.chart3d.renderer.RainbowScale;
import org.jfree.chart3d.renderer.Renderer3DChangeEvent;

/**
 * A renderer for 3D bubble charts. Each data point is rendered as a 
 * semi-transparent sphere. The radius of each sphere is mapped from the 
 * z-value (the third dimension) of the data point, and the color is mapped 
 * using a {@link RainbowScale} by default. 
 * <br><br>
 * This renderer is used with an {@link XYZPlot} and any {@link XYZDataset} 
 * instance.
 * <br><br>
 * NOTE: This class is serializable, but the serialization format is subject 
 * to change in future releases and should not be relied upon for persisting 
 * instances of this class.
 */
@SuppressWarnings("serial")
public class BubbleRenderer extends AbstractXYZRenderer 
        implements XYZRenderer, ColorScaleRenderer, Serializable {

    /** The minimum radius for the bubbles (in world units). */
    private double minRadius;
    
    /** The maximum radius for the bubbles (in world units). */
    private double maxRadius;
    
    /** 
     * The number of layers used to approximate the sphere. Higher values 
     * produce smoother spheres at the cost of performance. 
     */
    private int sphereLayers;
    
    /** The color scale used to determine the color of each bubble. */
    private ColorScale colorScale;
    
    /** 
     * The alpha transparency (0.0 to 1.0) for the exterior color of the 
     * bubbles. 
     */
    private float alpha;
    
    /** 
     * The alpha transparency (0.0 to 1.0) for the interior color of the 
     * bubbles. 
     */
    private float interiorAlpha;
    
    /** Flag that controls whether lighting effects are enabled. */
    private boolean lightingEnabled;
    
    /** The offsets for item labels, as a percentage of the radius. */
    private Offset3D itemLabelOffsetPercent;
    
    /**
     * Creates a new instance with default attribute values.
     */
    public BubbleRenderer() {
        super();
        this.minRadius = 0.10;
        this.maxRadius = 0.50;
        this.sphereLayers = 8;
        this.alpha = 0.6f;
        this.interiorAlpha = 0.3f;
        this.lightingEnabled = true;
        this.itemLabelOffsetPercent = new Offset3D(0.0, 1.0, 0.0);
    }
    
    /**
     * Returns the minimum radius for the bubbles (in world units).
     * The default value is {@code 0.10}.
     * 
     * @return The minimum radius. 
     */
    public double getMinRadius() {
        return this.minRadius;
    }
    
    /**
     * Sets the minimum radius for the bubbles (in world units) and sends a 
     * {@link Renderer3DChangeEvent} to all registered listeners.
     * 
     * @param radius  the minimum radius (must be positive). 
     */
    public void setMinRadius(double radius) {
        Args.positiveRequired(radius, "radius");
        this.minRadius = radius;
        fireChangeEvent(true);
    }
    
    /**
     * Returns the maximum radius for the bubbles (in world units).
     * The default value is {@code 0.50}.
     * 
     * @return The maximum radius. 
     */
    public double getMaxRadius() {
        return this.maxRadius;
    }
    
    /**
     * Sets the maximum radius for the bubbles (in world units) and sends a 
     * {@link Renderer3DChangeEvent} to all registered listeners.
     * 
     * @param radius  the maximum radius (must be positive and greater than 
     *     minRadius). 
     */
    public void setMaxRadius(double radius) {
        Args.positiveRequired(radius, "radius");
        this.maxRadius = radius;
        fireChangeEvent(true);
    }
    
    /**
     * Returns the number of layers used to approximate spheres. Higher 
     * values produce smoother spheres at the cost of performance. The 
     * default value is {@code 8}.
     * 
     * @return The number of sphere layers. 
     */
    public int getSphereLayers() {
        return this.sphereLayers;
    }
    
    /**
     * Sets the number of layers used to approximate spheres and sends a 
     * {@link Renderer3DChangeEvent} to all registered listeners.
     * 
     * @param layers  the number of layers (must be at least 2). 
     */
    public void setSphereLayers(int layers) {
        if (layers < 2) {
            throw new IllegalArgumentException("Must have at least 2 layers.");
        }
        this.sphereLayers = layers;
        fireChangeEvent(true);
    }
    
    /**
     * Returns the color scale used to determine the color of each bubble. 
     * By default this is a {@link RainbowScale} instance that maps colors 
     * based on the z-value.
     * 
     * @return The color scale (never {@code null}). 
     */
    @Override
    public ColorScale getColorScale() {
        return this.colorScale;
    }
    
    /**
     * Sets the color scale and sends a {@link Renderer3DChangeEvent} to all 
     * registered listeners.
     * 
     * @param colorScale  the color scale ({@code null} not permitted). 
     */
    public void setColorScale(ColorScale colorScale) {
        Args.nullNotPermitted(colorScale, "colorScale");
        this.colorScale = colorScale;
        fireChangeEvent(true);
    }
    
    /**
     * Returns the alpha transparency for the exterior of the bubbles.
     * The default value is {@code 0.6f}.
     * 
     * @return The alpha transparency (0.0 to 1.0). 
     */
    public float getAlpha() {
        return this.alpha;
    }
    
    /**
     * Sets the alpha transparency for the exterior of the bubbles and sends 
     * a {@link Renderer3DChangeEvent} to all registered listeners.
     * 
     * @param alpha  the alpha value (must be in the range 0.0f to 1.0f). 
     */
    public void setAlpha(float alpha) {
        if (alpha < 0.0f || alpha > 1.0f) {
            throw new IllegalArgumentException(
                    "Alpha must be in the range 0.0f to 1.0f.");
        }
        this.alpha = alpha;
        fireChangeEvent(true);
    }
    
    /**
     * Returns the alpha transparency for the interior of the bubbles.
     * The default value is {@code 0.3f}.
     * 
     * @return The interior alpha transparency (0.0 to 1.0). 
     */
    public float getInteriorAlpha() {
        return this.interiorAlpha;
    }
    
    /**
     * Sets the alpha transparency for the interior of the bubbles and sends 
     * a {@link Renderer3DChangeEvent} to all registered listeners.
     * 
     * @param alpha  the alpha value (must be in the range 0.0f to 1.0f). 
     */
    public void setInteriorAlpha(float alpha) {
        if (alpha < 0.0f || alpha > 1.0f) {
            throw new IllegalArgumentException(
                    "Alpha must be in the range 0.0f to 1.0f.");
        }
        this.interiorAlpha = alpha;
        fireChangeEvent(true);
    }
    
    /**
     * Returns {@code true} if lighting is enabled for the bubbles, and 
     * {@code false} otherwise. When lighting is enabled, the renderer 
     * uses more sophisticated color gradients to simulate lighting effects 
     * (though this currently provides subtle effects due to the use of 
     * spheres). The default value is {@code true}.
     * 
     * @return A boolean. 
     */
    public boolean isLightingEnabled() {
        return this.lightingEnabled;
    }
    
    /**
     * Sets the flag that controls whether lighting effects are enabled and 
     * sends a {@link Renderer3DChangeEvent} to all registered listeners.
     * 
     * @param enabled  the new flag value. 
     */
    public void setLightingEnabled(boolean enabled) {
        this.lightingEnabled = enabled;
        fireChangeEvent(true);
    }
    
    /**
     * Returns the item label offsets.
     * 
     * @return The item label offsets (never {@code null}).
     */
    public Offset3D getItemLabelOffsetPercent() {
        return this.itemLabelOffsetPercent;
    }
    
    /**
     * Sets the item label offsets and sends a change event to all registered
     * listeners.
     * 
     * @param offset  the new offset ({@code null} not permitted).
     */
    public void setItemLabelOffsetPercent(Offset3D offset) {
        Args.nullNotPermitted(offset, "offset");
        this.itemLabelOffsetPercent = offset;
        fireChangeEvent(true);
    }
    
    /**
     * Applies the alpha transparency to a color.
     * 
     * @param color  the source color ({@code null} not permitted).
     * @param alpha  the alpha value (0.0f to 1.0f).
     * 
     * @return A new color with the specified alpha. 
     */
    private Color applyAlpha(Color color, float alpha) {
        int rgb = color.getRGB();
        int a = Math.round(alpha * 255);
        return new Color((rgb & 0x00FFFFFF) | (a << 24), true);
    }
    
    /**
     * Composes a single data item as a sphere (bubble) and adds it to the 
     * specified world.
     * 
     * @param dataset the dataset ({@code null} not permitted).
     * @param series  the series index.
     * @param item  the item index.
     * @param world  the world ({@code null} not permitted).
     * @param dimensions  the dimensions ({@code null} not permitted).
     * @param xOffset  the x-offset.
     * @param yOffset  the y-offset.
     * @param zOffset  the z-offset.
     */
    @Override
    @SuppressWarnings("unchecked")
    public void composeItem(XYZDataset dataset, int series, int item, 
        World world, Dimension3D dimensions, double xOffset, double yOffset, 
        double zOffset) {
    
        double x = dataset.getX(series, item);
        double y = dataset.getY(series, item);
        double z = dataset.getZ(series, item);
    
        XYZPlot plot = getPlot();
        Axis3D xAxis = plot.getXAxis();
        Axis3D yAxis = plot.getYAxis();
        Axis3D zAxis = plot.getZAxis();
    
        Dimension3D dim = plot.getDimensions();
        double xx = xAxis.translateToWorld(x, dim.getWidth());
        double yy = yAxis.translateToWorld(y, dim.getHeight());
        double zz = zAxis.translateToWorld(z, dim.getDepth());
        
        double cx = xx + xOffset;
        double cy = yy + yOffset;
        double cz = zz + zOffset;
        
        Range zRange = plot.getZAxis().getRange();
        if (!zRange.contains(z)) {
            return;
        }
        
        double zPercent = zRange.percent(z);
        double radius = this.minRadius 
                + zPercent * (this.maxRadius - this.minRadius);
        
        double dimMin = Math.min(Math.min(dim.getWidth(), dim.getHeight()), 
                dim.getDepth());
        radius = Math.min(radius, dimMin * 0.45);
        
        Color baseColor;
        if (this.colorScale != null) {
            baseColor = this.colorScale.valueToColor(z);
        } else {
            baseColor = getColorSource().getColor(series, item);
        }
        
        Color extColor = applyAlpha(baseColor, this.alpha);
        Color intColor = applyAlpha(baseColor, this.interiorAlpha);
        
        Object3D sphere = Object3D.createSphere(radius, this.sphereLayers, 
                cx, cy, cz, extColor, intColor);
        
        Comparable<?> seriesKey = dataset.getSeriesKey(series);
        XYZItemKey itemKey = new XYZItemKey(seriesKey, item);
        sphere.setProperty(Object3D.ITEM_KEY, itemKey);
        world.add(sphere);
        
        if (getItemLabelGenerator() != null) {
            String label = getItemLabelGenerator().generateItemLabel(dataset,
                    seriesKey, item);
            if (label != null) {
                double dx = this.itemLabelOffsetPercent.getDX() * radius;
                double dy = this.itemLabelOffsetPercent.getDY() * radius;
                double dz = this.itemLabelOffsetPercent.getDZ() * radius;
                Object3D labelObj = Object3D.createLabelObject(label, 
                        getItemLabelFont(), getItemLabelColor(), 
                        getItemLabelBackgroundColor(), cx + dx, cy + dy, 
                        cz + dz, false, true);
                labelObj.setProperty(Object3D.ITEM_KEY, itemKey);
                world.add(labelObj);
            }
        }
    }

    /**
     * Tests this renderer for equality with an arbitrary object.
     * 
     * @param obj  the object to test ({@code null} permitted).
     * 
     * @return A boolean. 
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof BubbleRenderer)) {
            return false;
        }
        BubbleRenderer that = (BubbleRenderer) obj;
        if (this.minRadius != that.minRadius) {
            return false;
        }
        if (this.maxRadius != that.maxRadius) {
            return false;
        }
        if (this.sphereLayers != that.sphereLayers) {
            return false;
        }
        if (this.alpha != that.alpha) {
            return false;
        }
        if (this.interiorAlpha != that.interiorAlpha) {
            return false;
        }
        if (this.lightingEnabled != that.lightingEnabled) {
            return false;
        }
        if (!ObjectUtils.equals(this.colorScale, that.colorScale)) {
            return false;
        }
        if (!this.itemLabelOffsetPercent.equals(that.itemLabelOffsetPercent)) {
            return false;
        }
        return super.equals(obj);
    }
}
