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

package org.jfree.chart3d.plot;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

import org.jfree.chart3d.axis.ValueAxis3D;
import org.jfree.chart3d.data.Dataset3DChangeEvent;
import org.jfree.chart3d.data.Range;
import org.jfree.chart3d.data.xyz.XYZDataset;
import org.jfree.chart3d.internal.Args;
import org.jfree.chart3d.internal.SerialUtils;
import org.jfree.chart3d.renderer.RainbowScale;
import org.jfree.chart3d.renderer.xyz.BubbleRenderer;
import org.jfree.chart3d.renderer.xyz.XYZRenderer;

/**
 * A 3D plot for bubble charts, using a {@link XYZDataset} rendered via a
 * {@link BubbleRenderer}. This plot subclass automatically ensures that the
 * renderer's {@link RainbowScale} is kept in sync with the z-axis range.
 * <br><br>
 * NOTE: This class is serializable, but the serialization format is subject 
 * to change in future releases and should not be relied upon for persisting 
 * instances of this class.
 */
@SuppressWarnings("serial")
public class BubblePlot3D extends XYZPlot implements Serializable {

    /**
     * Creates a new plot with the specified dataset, renderer and axes.
     * 
     * @param dataset  the dataset ({@code null} not permitted).
     * @param renderer  the renderer ({@code null} not permitted).
     * @param xAxis  the x-axis ({@code null} not permitted).
     * @param yAxis  the y-axis ({@code null} not permitted).
     * @param zAxis  the z-axis ({@code null} not permitted).
     */
    public BubblePlot3D(XYZDataset dataset, XYZRenderer renderer, 
            ValueAxis3D xAxis, ValueAxis3D yAxis, ValueAxis3D zAxis) {
        super(dataset, renderer, xAxis, yAxis, zAxis);
        Args.nullNotPermitted(renderer, "renderer");
        initColorScale();
    }
    
    /**
     * Initializes the color scale for the renderer. If the renderer is a 
     * {@link BubbleRenderer} and does not yet have a color scale, a default
     * {@link RainbowScale} is created.
     */
    private void initColorScale() {
        XYZRenderer renderer = getRenderer();
        if (renderer instanceof BubbleRenderer) {
            BubbleRenderer bubbleRenderer = (BubbleRenderer) renderer;
            if (bubbleRenderer.getColorScale() == null) {
                Range zRange = getZAxis().getRange();
                bubbleRenderer.setColorScale(new RainbowScale(zRange));
            }
        }
    }

    /**
     * Sets the renderer for the plot and sends a {@link Plot3DChangeEvent}
     * to all registered listeners. If the renderer is a 
     * {@link BubbleRenderer}, the color scale is automatically configured.
     * 
     * @param renderer  the renderer ({@code null} not permitted). 
     */
    @Override
    public void setRenderer(XYZRenderer renderer) {
        super.setRenderer(renderer);
        initColorScale();
    }

    /**
     * Receives notification that the plot's dataset has changed, and 
     * responds by reconfiguring the color scale if necessary and passing 
     * on a {@link Plot3DChangeEvent} to the plot's registered listeners.
     * 
     * @param event  the event. 
     */
    @Override
    public void datasetChanged(Dataset3DChangeEvent event) {
        super.datasetChanged(event);
        updateColorScaleRange();
    }
    
    /**
     * Updates the color scale range to match the current z-axis range. This
     * is called automatically when the dataset changes.
     */
    public void updateColorScaleRange() {
        XYZRenderer renderer = getRenderer();
        if (renderer instanceof BubbleRenderer) {
            BubbleRenderer bubbleRenderer = (BubbleRenderer) renderer;
            if (bubbleRenderer.getColorScale() instanceof RainbowScale) {
                Range currentRange = bubbleRenderer.getColorScale().getRange();
                Range newRange = getZAxis().getRange();
                if (!currentRange.equals(newRange)) {
                    bubbleRenderer.setColorScale(new RainbowScale(newRange));
                }
            }
        }
    }
    
    /**
     * Provides serialization support.
     *
     * @param stream  the output stream.
     *
     * @throws IOException  if there is an I/O error.
     */
    private void writeObject(ObjectOutputStream stream) throws IOException {
        stream.defaultWriteObject();
    }

    /**
     * Provides serialization support.
     *
     * @param stream  the input stream.
     *
     * @throws IOException  if there is an I/O error.
     * @throws ClassNotFoundException  if there is a classpath problem.
     */
    private void readObject(ObjectInputStream stream)
        throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
    }
}
