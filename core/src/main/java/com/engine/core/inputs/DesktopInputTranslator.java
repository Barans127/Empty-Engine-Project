package com.engine.core.inputs;

import com.badlogic.gdx.InputAdapter;
import com.engine.core.root.GdxWrapper;

/** Handling desktop inputs. Key presses and mouse movement. Touch inputs and gestures are handled in gestureDetector. */
public class DesktopInputTranslator extends InputAdapter {
	private final GdxWrapper p;

	public DesktopInputTranslator(GdxWrapper p) {
		this.p = p;
	}

    /* These controls are not handled by gesture detector. Usually they are used in desktop version. */
	@Override
	public boolean keyDown(int keycode) {
		return p.keyDown(keycode);
	}

	@Override
	public boolean keyUp(int keycode) {
		return p.keyUp(keycode);
	}

	@Override
	public boolean keyTyped(char character) {
		return p.keyTyped(character);
	}

	@Override
	public boolean mouseMoved(int screenX, int screenY) {
		return p.mouseMoved(screenX, screenY);
	}

	@Override
	public boolean scrolled(float amountX, float amountY){
        return p.scrolled(amountX, amountY);
    }
}
