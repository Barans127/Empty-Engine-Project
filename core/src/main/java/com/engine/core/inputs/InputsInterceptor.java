package com.engine.core.inputs;

import com.badlogic.gdx.math.Vector2;

/**
 * implement this to catch inputs with <code>TopPainter</code>
 */
// TODO: getPositioning should not exist. Make it simpler - the owner who adds must specify which one
    // world or HUD inputs. It also should have shouldKeep() fun as EndOfFrameTask has it now.
public interface InputsInterceptor {
    default boolean touchDown(float x, float y, int pointer, int button) {
        return false;
    }

    default boolean keyDown(int keycode) {
        return false;
    }

    default boolean keyUp(int keycode) {
        return false;
    }

    default boolean mouseMoved(float x, float y) {
        return false;
    }

    default boolean keyTyped(char e) {
        return false;
    }

    default boolean scrolled(float amountX, float amountY) {
        return false;
    }

    default boolean tap(float x, float y, int count, int button) {
        return false;
    }

    default boolean longPress(float x, float y) {
        return false;
    }

    default boolean fling(float velocityX, float velocityY, int button) {
        return false;
    }

    default boolean pan(float x, float y, float deltaX, float deltaY) {
        return false;
    }

    default boolean panStop(float x, float y, int pointer, int button) {
        return false;
    }

    default boolean zoom(float initialDistance, float distance) {
        return false;
    }

    default boolean pinch(Vector2 initialPointer1, Vector2 initialPointer2, Vector2 pointer1, Vector2 pointer2) {
        return false;
    }

    default void pinchStop() {

    }

    void release();

    /**
     * coords will be translated by using <code>Window.fixed</code> or <code>Window.absolute</code>
     */
    default int getPositioning() {
        return 0;
    }
}
