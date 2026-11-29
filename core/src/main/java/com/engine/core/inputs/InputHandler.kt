package com.engine.core.inputs

import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import com.engine.core.Engine
import com.engine.ui.controls.Control
import com.engine.ui.controls.Window

/** The app input handler. */
class InputHandler {
    /* TODO: This should handle all app inputs (extract handling from main app).
    * Input interceptors which were handled inside TopPainter should also move here.
    * Any other event handling goes here.
    * All functions here are copied from old TopPainter. It handles InputsInterceptor. Fix it.
    * Functions which added or removed inputs are not copied. They were simple. You can add new one, its not hard.
    * Make a list and append to it. Don't make public array, better functions. Use InputInterceptor interface.
     */

    // TODO all these should have separate class to handle inputs.
    fun pinchStop() {
        for (a in inputs.indices.reversed()) {
            inputs.get(a).pinchStop()
        }
    }

    fun pinch(initialPointer1: Vector2, initialPointer2: Vector2, pointer1: Vector2, pointer2: Vector2): Boolean {
        for (a in inputs.indices.reversed()) {
            val p = Engine.getInstance()
            val k: InputsInterceptor = inputs.get(a)
            val mouseCoords: Vector3
            var contrPos = -1
            if (k is Control) {
                contrPos = k.getController().getPositioning()
            }
            if (k.getPositioning() == Window.fixedView || (k.getPositioning() == Window.relativeView && contrPos == Window.fixedView)) {
//				mouseCoords.set(initialPointer1, 0); // kiekvieno vectoriaus cord pakeitimas į fixed world kordinates.
                mouseCoords = p.screenToFixedCoords(initialPointer1.x, initialPointer1.y)
                initialPointer1.set(mouseCoords.x, mouseCoords.y)
                mouseCoords.set(initialPointer2, 0f)
                p.screenToFixedCoords(mouseCoords)
                initialPointer2.set(mouseCoords.x, mouseCoords.y)
                mouseCoords.set(pointer1, 0f)
                p.screenToFixedCoords(mouseCoords)
                pointer1.set(mouseCoords.x, mouseCoords.y)
                mouseCoords.set(pointer2, 0f)
                p.screenToFixedCoords(mouseCoords)
                pointer2.set(mouseCoords.x, mouseCoords.y)
            } else {
//				mouseCoords.set(initialPointer1, 0); // kiekvieno vectoriaus cord pakeitimas į world kordinates.
                mouseCoords = p.screenToWorldCoords(initialPointer1.x, initialPointer1.y)
                initialPointer1.set(mouseCoords.x, mouseCoords.y)
                mouseCoords.set(initialPointer2, 0f)
                p.screenToWorldCoords(mouseCoords)
                initialPointer2.set(mouseCoords.x, mouseCoords.y)
                mouseCoords.set(pointer1, 0f)
                p.screenToWorldCoords(mouseCoords)
                pointer1.set(mouseCoords.x, mouseCoords.y)
                mouseCoords.set(pointer2, 0f)
                p.screenToWorldCoords(mouseCoords)
                pointer2.set(mouseCoords.x, mouseCoords.y)
            }
            if (k.pinch(initialPointer1, initialPointer2, pointer1, pointer2)) {
                return true
            }
        }
        return false
    }

    fun zoom(initialDistance: Float, distance: Float): Boolean {
        for (a in inputs.indices.reversed()) {
            if (inputs.get(a).zoom(initialDistance, distance)) {
                return true
            }
        }
        return false
    }

    fun panStop(x: Float, y: Float, pointer: Int, button: Int): Boolean {
        for (a in inputs.indices.reversed()) {
            val k: InputsInterceptor = inputs.get(a)
            val e = realCoords(k, x, y)
            if (k.panStop(e.x, e.y, pointer, button)) {
                return true
            }
        }
        return false
    }

    fun pan(x: Float, y: Float, deltaX: Float, deltaY: Float): Boolean {
        for (a in inputs.indices.reversed()) {
            val k: InputsInterceptor = inputs.get(a)
            val e = realCoords(k, x, y)
            if (k.pan(e.x, e.y, deltaX, deltaY)) {
                return true
            }
        }
        return false
    }

    fun fling(velocityX: Float, velocityY: Float, button: Int): Boolean {
        for (a in inputs.indices.reversed()) {
            if (inputs.get(a).fling(velocityX, velocityY, button)) {
                return true
            }
        }
        return false
    }

    fun longPress(x: Float, y: Float): Boolean {
        for (a in inputs.indices.reversed()) {
            val k: InputsInterceptor = inputs.get(a)
            val e = realCoords(k, x, y)
            if (k.longPress(e.x, e.y)) {
                return true
            }
        }
        return false
    }

    fun tap(x: Float, y: Float, count: Int, button: Int): Boolean {
        for (a in inputs.indices.reversed()) {
            val k: InputsInterceptor = inputs.get(a)
            val e = realCoords(k, x, y)
            if (k.tap(e.x, e.y, count, button)) {
                return true
            }
        }
        return false
    }

    fun scrolled(amountX: Float, amountY: Float): Boolean {
        for (a in inputs.indices.reversed()) {
            if (inputs.get(a).scrolled(amountX, amountY)) {
                return true
            }
        }
        return false
    }

    fun keyTyped(e: Char): Boolean {
        for (a in inputs.indices.reversed()) {
            if (inputs.get(a).keyTyped(e)) {
                return true
            }
        }
        return false
    }

    fun mouseMoved(x: Float, y: Float): Boolean {
        for (a in inputs.indices.reversed()) {
            val k: InputsInterceptor = inputs.get(a)
            val e = realCoords(k, x, y)
            if (k.mouseMoved(e.x, e.y)) {
                return true
            }
        }
        return false
    }

    fun keyUp(keycode: Int): Boolean {
        for (a in inputs.indices.reversed()) {
            if (inputs.get(a).keyUp(keycode)) {
                return true
            }
        }
        return false
    }

    fun keyDown(keycode: Int): Boolean {
        for (a in inputs.indices.reversed()) {
            if (inputs.get(a).keyDown(keycode)) {
                return true
            }
        }
        return false
    }

    fun touchDown(x: Float, y: Float, pointer: Int, button: Int): Boolean {
        for (a in inputs.indices.reversed()) {
            val k: InputsInterceptor = inputs.get(a)
            val e = realCoords(k, x, y)
            if (k.touchDown(e.x, e.y, pointer, button)) {
                return true
            }
        }
        return false
    }

    // TODO more like utils functions.
    private fun realCoords(e: InputsInterceptor, x: Float, y: Float): Vector3 {
//		mouseCoords.set(screenX, screenY, 0);
        var contrPos = -1
        if (e is Control) {
            contrPos = e.getAbstractPositioning()
        }
        if (e.getPositioning() == Window.fixedView || (e.getPositioning() == Window.relativeView && contrPos == Window.fixedView)) {
            return Engine.getInstance().screenToFixedCoords(x, y)
        } else {
            return Engine.getInstance().screenToWorldCoords(x, y)
        }
    }
}
