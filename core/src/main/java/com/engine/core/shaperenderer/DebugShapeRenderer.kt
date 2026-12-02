package com.engine.core.shaperenderer

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Camera
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType
import com.badlogic.gdx.utils.Disposable
import com.engine.core.root.GdxWrapper

/**
 * Simplify shapes drawing. Works only on engine framework.
 * Use fill color for shape inner color and stroke color for its edges.
 * You can change camera anytime.
 * Usually this tool should be used for debug purposes.
 */
class DebugShapeRenderer(
    val gdxWrapper: GdxWrapper,
    camera: Camera = gdxWrapper.absoluteCamera,
    val shapeRenderer: ShapeRenderer = CustomShapeRenderer(),
) : Disposable {
    val strokeColor: Color = Color()
    val fillColor: Color = Color()
    var isFilled: Boolean = true
    var hasStroke: Boolean = true
    var strokeWeight: Float = 1f
    var rectangleMode: RectangleMode = RectangleMode.bottom_left
    var ellipseMode: EllipseMode = EllipseMode.center

    var camera: Camera = camera
        set(value) {
            field = value
            frameId = 0 // This will force projection matrix update
        }

    private var frameId: Long = 0;

    override fun dispose() {
        shapeRenderer.dispose()
    }

    enum class RectangleMode {
        bottom_left,
        center,
    }

    enum class EllipseMode {
        bottom_left,
        center,
    }

    /**
     * This is used to update projection only once per frame, since during the frame there could be many
     * shape draw calls.
    */
    private fun updateProjection(){
        val currentFrameId = Gdx.graphics.frameId

        if (currentFrameId != frameId) {
            shapeRenderer.projectionMatrix = this@DebugShapeRenderer.camera.combined
            frameId = currentFrameId
        }
    }

    /* Shape drawing */

    /**
     * Draws rectangle in given point and size.
     * Use rectangleMode to specify how given point should draw rectangle.
     * Use fillColor, strokeColor to choose color for rectangle.
     * Use isFill/hasStroke to remove or add fill/stroke.
     */
    fun rect(x: Float, y: Float, w: Float, h: Float) {
        updateProjection()

        val forceTint = gdxWrapper.forceColor
        val batch = gdxWrapper.batch
        val isBatchDrawing = batch.isDrawing

        if (isBatchDrawing) {
            batch.end()
        }

        var x = x
        var y = y
        if (rectangleMode == RectangleMode.center) {
            x -= w / 2
            y -= h / 2
        }
        if (isFilled) {
            shapeRenderer.begin(ShapeType.Filled)
            if (fillColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            shapeRenderer.setColor(
                fillColor.r * forceTint.r,
                fillColor.g * forceTint.g,
                fillColor.b * forceTint.b,
                fillColor.a * forceTint.a,
            )
            shapeRenderer.rect(x, y, w, h)
            shapeRenderer.end()
        }
        if (hasStroke) {
            shapeRenderer.begin(ShapeType.Filled)
            if (strokeColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            shapeRenderer.setColor(
                strokeColor.r * forceTint.r,
                strokeColor.g * forceTint.g,
                strokeColor.b * forceTint.b,
                strokeColor.a * forceTint.a,
            )
            val half: Float = strokeWeight / 2f
            shapeRenderer.rectLine(x - half, y, x + w + half, y, strokeWeight)
            shapeRenderer.rectLine(x, y, x, y + h, strokeWeight)
            shapeRenderer.rectLine(x + w, y, x + w, y + h, strokeWeight)
            shapeRenderer.rectLine(x - half, y + h, x + w + half, y + h, strokeWeight)
            shapeRenderer.end()
        }

        if (isBatchDrawing) batch.begin()
    }

    /** Draw rect in given coords and size, rotates it by given degrees over origin point.
     * Use rectangleMode to specify how given point should draw rectangle.
     * Use fillColor, strokeColor to choose color for rectangle.
     * Use isFill/hasStroke to remove or add fill/stroke.
     * */
    fun rect(x: Float, y: Float, w: Float, h: Float, originX: Float, originY: Float, degrees: Float) {
        updateProjection()

        val forceTint = gdxWrapper.forceColor
        val batch = gdxWrapper.batch
        val isBatchDrawing = batch.isDrawing

        if (isBatchDrawing) {
            batch.end()
        }

        var x = x
        var y = y
        if (rectangleMode === RectangleMode.center) {
            x -= w / 2
            y -= h / 2
        }
        if (isFilled) {
            shapeRenderer.begin(ShapeType.Filled)
            if (fillColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            shapeRenderer.setColor(
                fillColor.r * forceTint.r,
                fillColor.g * forceTint.g,
                fillColor.b * forceTint.b,
                fillColor.a * forceTint.a,
            )
            shapeRenderer.rect(x, y, originX, originY, w, h, 1f, 1f, degrees)
            shapeRenderer.end()
        }
        if (hasStroke) {
            shapeRenderer.begin(ShapeType.Line)
            if (strokeColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            Gdx.gl.glLineWidth(strokeWeight)
            shapeRenderer.setColor(
                strokeColor.r * forceTint.r,
                strokeColor.g * forceTint.g,
                strokeColor.b * forceTint.b,
                strokeColor.a * forceTint.a,
            )
            shapeRenderer.rect(x, y, originX, originY, w, h, 1f, 1f, degrees)
            shapeRenderer.end()
        }

        if (isBatchDrawing) batch.begin()
    }

    /** Draws line and makes round endings if specified.
     * Use strokeColor to draw line. Fill has no effect.
     * Make sure hasStroke is true.
     * x1, y1 - first point, x2, y2 - second point.
     * @param roundStart - round starting.
     * @param roundEnd - round ending.
     */
    fun line(x1: Float, y1: Float, x2: Float, y2: Float, roundStart: Boolean = true, roundEnd: Boolean = true) {
        if (hasStroke) {
            updateProjection()

            val forceTint = gdxWrapper.forceColor
            val batch = gdxWrapper.batch
            val isBatchDrawing = batch.isDrawing

            if (isBatchDrawing) {
                batch.end()
            }

            shapeRenderer.begin(ShapeType.Filled)
            if (strokeColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            shapeRenderer.setColor(
                strokeColor.r * forceTint.r,
                strokeColor.g * forceTint.g,
                strokeColor.b * forceTint.b,
                strokeColor.a * forceTint.a,
            )
            val half = strokeWeight / 2f
            if (roundStart) shapeRenderer.circle(x1, y1, half)
            if (roundEnd) shapeRenderer.circle(x2, y2, half)
            shapeRenderer.rectLine(x1, y1, x2, y2, strokeWeight)
            shapeRenderer.end()

            if (isBatchDrawing) batch.begin()
        }
    }

    /**
     * Draw rect in given coords and size with rounded corners
     * Use rectangleMode to specify how given point should draw rectangle.
     * Use fillColor, strokeColor to choose color for rectangle.
     * Use isFill/hasStroke to remove or add fill/stroke.
     * You may choose rounded corners degree - right now different angles does not work, so best is to use same
     * value for all 4 corners.
     * r1 - right top
     * r2 - Left top
     * r3 - left bottom
     * r4 - right bottom
     */
    fun rect(x: Float, y: Float, w: Float, h: Float, r1: Float, r2: Float = r1, r3: Float = r1, r4: Float = r1) {
        updateProjection()

        val forceTint = gdxWrapper.forceColor
        val batch = gdxWrapper.batch
        val isBatchDrawing = batch.isDrawing

        if (isBatchDrawing) {
            batch.end()
        }

        var x = x
        var y = y
        if (rectangleMode == RectangleMode.center) {
            x -= w / 2
            y -= h / 2
        }
        val difTop = r1.coerceAtLeast(r2)
        val difBot = r3.coerceAtLeast(r4)
        val ny = y + difTop
        val leny = h - difBot * 2
        val difRight = r1.coerceAtLeast(r4)
        val difLeft = r3.coerceAtLeast(r2)
        val nx = x + difRight
        val len = w - difLeft * 2
        if (isFilled) {
            shapeRenderer.begin(ShapeType.Filled)
            if (fillColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            shapeRenderer.setColor(
                fillColor.r * forceTint.r,
                fillColor.g * forceTint.g,
                fillColor.b * forceTint.b,
                fillColor.a * forceTint.a
            )
            shapeRenderer.arc(x + r1, y + r1, r1, 180f, 90f)
            shapeRenderer.arc(x + w - r2, y + r2, r2, 270f, 90f)
            shapeRenderer.arc(x + w - r3, y + h - r3, r3, 0f, 90f)
            shapeRenderer.arc(x + r4, y + h - r4, r4, 90f, 90f)
            // inside rectangle, smaller from sides.
            // inside rectangle, smaller from top and bottom.
            shapeRenderer.rect(nx, ny, len, leny)
            // left side
            shapeRenderer.rect(x, ny, r1, leny)
            // right side
            shapeRenderer.rect(x + w - r3, ny, r3, leny)
            // top
            shapeRenderer.rect(nx, y, len, r1)
            // bottom
            shapeRenderer.rect(nx, y + h - r4, len, r4)
            shapeRenderer.end()
        }
        if (hasStroke) { // Different corners does not work...
            shapeRenderer.begin(ShapeType.Filled)
            if (strokeColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            shapeRenderer.setColor(
                strokeColor.r * forceTint.r,
                strokeColor.g * forceTint.g,
                strokeColor.b * forceTint.b,
                strokeColor.a * forceTint.a
            )
            shapeRenderer.rectLine(x, ny, x, ny + leny, strokeWeight)
            shapeRenderer.rectLine(x + w, ny, x + w, ny + leny, strokeWeight)
            shapeRenderer.rectLine(nx, y, nx + len, y, strokeWeight)
            shapeRenderer.rectLine(nx, y + h, nx + len, y + h, strokeWeight)
            shapeRenderer.end()
            shapeRenderer.begin(ShapeType.Line)
            Gdx.gl.glLineWidth(strokeWeight)
            shapeRenderer.arc(x + r1, y + r1, r1, 180f, 90f)
            shapeRenderer.arc(x + w - r2, y + r2, r2, 270f, 90f)
            shapeRenderer.arc(x + w - r3, y + h - r3, r3, 0f, 90f)
            shapeRenderer.arc(x + r4, y + h - r4, r4, 90f, 90f)
            shapeRenderer.end()
        }

        if (isBatchDrawing) batch.begin()
    }

    /**
     * Draws a triangle in x/y plane
     * Use fillColor, strokeColor to choose color for triangle.
     * Use isFill/hasStroke to remove or add fill/stroke.
     */
    fun triangle(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
        updateProjection()

        val forceTint = gdxWrapper.forceColor
        val batch = gdxWrapper.batch
        val isBatchDrawing = batch.isDrawing

        if (isBatchDrawing) {
            batch.end()
        }

        if (isFilled) {
            shapeRenderer.begin(ShapeType.Filled)
            if (fillColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            shapeRenderer.setColor(
                fillColor.r * forceTint.r,
                fillColor.g * forceTint.g,
                fillColor.b * forceTint.b,
                fillColor.a * forceTint.a,
            )
            shapeRenderer.triangle(x1, y1, x2, y2, x3, y3)
            shapeRenderer.end()
        }
        if (hasStroke) {
            shapeRenderer.begin(ShapeType.Line)
            if (strokeColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            shapeRenderer.setColor(
                strokeColor.r * forceTint.r,
                strokeColor.g * forceTint.g,
                strokeColor.b * forceTint.b,
                strokeColor.a * forceTint.a,
            )
            Gdx.gl.glLineWidth(strokeWeight)
            shapeRenderer.triangle(x1, y1, x2, y2, x3, y3)
            shapeRenderer.end()
        }

        if (isBatchDrawing) batch.begin()
    }

    /** Draws ellipse in specified point with specified size.
     * Use EllipseMode to set ellipse drawing mode.
     * Use fillColor, strokeColor to choose color for ellipse.
     * Use isFill/hasStroke to remove or add fill/stroke. */
    fun ellipse(x: Float, y: Float, width: Float, height: Float) {
        updateProjection()

        val forceTint = gdxWrapper.forceColor
        val batch = gdxWrapper.batch
        val isBatchDrawing = batch.isDrawing

        if (isBatchDrawing) {
            batch.end()
        }

        var x = x
        var y = y
        if (ellipseMode === EllipseMode.center) {
            x -= width / 2
            y -= height / 2
        }
        if (isFilled) {
            shapeRenderer.begin(ShapeType.Filled)
            if (fillColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            shapeRenderer.setColor(
                fillColor.r * forceTint.r,
                fillColor.g * forceTint.g,
                fillColor.b * forceTint.b,
                fillColor.a * forceTint.a,
            )
            shapeRenderer.ellipse(x, y, width, height)
            shapeRenderer.end()
        }
        if (hasStroke) {
            shapeRenderer.begin(ShapeType.Line)
            if (strokeColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            shapeRenderer.setColor(
                strokeColor.r * forceTint.r,
                strokeColor.g * forceTint.g,
                strokeColor.b * forceTint.b,
                strokeColor.a * forceTint.a,
            )
            Gdx.gl.glLineWidth(strokeWeight)
            shapeRenderer.ellipse(x, y, width, height)
            shapeRenderer.end()
        }

        if (isBatchDrawing) batch.begin()
    }

    /**
     * Draws curve.
     * Use strokeColor to draw curve. Fill has no effect.
     * Make sure hasStroke is true.
     * */
    fun curve(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, x4: Float, y4: Float) {
        if (hasStroke) {
            updateProjection()

            val forceTint = gdxWrapper.forceColor
            val batch = gdxWrapper.batch
            val isBatchDrawing = batch.isDrawing

            if (isBatchDrawing) {
                batch.end()
            }

            shapeRenderer.begin(ShapeType.Line)
            if (strokeColor.a < 1) {
                Gdx.gl.glEnable(GL20.GL_BLEND)
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            shapeRenderer.setColor(
                strokeColor.r * forceTint.r,
                strokeColor.g * forceTint.g,
                strokeColor.b * forceTint.b,
                strokeColor.a * forceTint.a,
            )
            Gdx.gl.glLineWidth(strokeWeight)
            shapeRenderer.curve(x1, y1, x2, y2, x3, y3, x4, y4, 20)
            shapeRenderer.end()

            if (isBatchDrawing) batch.begin()
        }
    }
}
