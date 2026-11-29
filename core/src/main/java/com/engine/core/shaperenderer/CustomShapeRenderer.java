package com.engine.core.shaperenderer;

import com.badlogic.gdx.graphics.glutils.ImmediateModeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * The Only difference from LibGDX {@link ShapeRenderer} is that {@link #arc(float, float, float, float, float, int)}
 * method does not draw inside lines. Anything else is the same. Whole purpose of this class was to make it possible
 * for {@link DebugShapeRenderer} draw rectangle with rounded corners.
 */
public class CustomShapeRenderer extends ShapeRenderer {
    private final ImmediateModeRenderer renderer;

    public CustomShapeRenderer() {
        renderer = getRenderer();
    }

    @Override
    public void arc(float x, float y, float radius, float start, float degrees, int segments) {
        // Copied from LibGDX. Modified to remove inside lines.
        if (segments <= 0) throw new IllegalArgumentException("segments must be > 0.");
        float colorBits = getColor().toFloatBits();
        float theta = (2 * MathUtils.PI * (degrees / 360.0f)) / segments;
        float cos = MathUtils.cos(theta);
        float sin = MathUtils.sin(theta);
        float cx = radius * MathUtils.cos(start * MathUtils.degreesToRadians);
        float cy = radius * MathUtils.sin(start * MathUtils.degreesToRadians);

        if (getCurrentType() == ShapeType.Line) {
            for (int i = 0; i < segments; i++) {
                renderer.color(colorBits);
                renderer.vertex(x + cx, y + cy, 0);
                float temp = cx;
                cx = cos * cx - sin * cy;
                cy = sin * temp + cos * cy;
                renderer.color(colorBits);
                renderer.vertex(x + cx, y + cy, 0);
            }
        } else {
            for (int i = 0; i < segments; i++) {
                renderer.color(colorBits);
                renderer.vertex(x, y, 0);
                renderer.color(colorBits);
                renderer.vertex(x + cx, y + cy, 0);
                float temp = cx;
                cx = cos * cx - sin * cy;
                cy = sin * temp + cos * cy;
                renderer.color(colorBits);
                renderer.vertex(x + cx, y + cy, 0);
            }
            renderer.color(colorBits);
            renderer.vertex(x, y, 0);
            renderer.color(colorBits);
            renderer.vertex(x + cx, y + cy, 0);
            cx = 0;
            cy = 0;
            renderer.color(colorBits);
            renderer.vertex(x + cx, y + cy, 0);
        }
    }
}
