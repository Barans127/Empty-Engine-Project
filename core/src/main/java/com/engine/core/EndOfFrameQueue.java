package com.engine.core;

import com.badlogic.gdx.Gdx;

import java.util.ArrayList;

/** Handles post frame runners. You can use those runners to draw on top of everything, or just
 * update some logic. */
public class EndOfFrameQueue {
	private static EndOfFrameQueue instance;

	// esami daiktai.
	private final ArrayList<EndOfFrameTask> tops = new ArrayList<>(10); // tiesiog leis piešt ant viršaus
	private final ArrayList<Boolean> topsPosition = new ArrayList<>(10);
    // TODO Toast can handle itself. No need to separate it here.

    // TODO make it enums.
	public static final int userDrop = 0;
	public static final int formChangeDrop = 1;
	public static final int popupShowUpDrop = 2;

	private EndOfFrameQueue() {}

    // TODO does it need to be private? Does instance has to be static?
	/** initializes top painter instance. This is done automatically when engine is initialized. Call this if you need to use <code>TopPainter</code>
	 * before initializing Engine. */
	public static void initialize(){
		if (instance == null){
			instance = new EndOfFrameQueue();
		}
		Engine p = Engine.getInstance();
		if (p != null) {
			Engine.getInstance().setTopper(instance);
		}
	}

	public static boolean containsMainDraw(EndOfFrameTask e){
		return instance.tops.contains(e);
	}

	/** Pieš fixed valdymą. */
	public static void addPaintOnTop(EndOfFrameTask e){
		addPaintOnTop(e, true); // default piešia fixed vaizdą.
	}

	/**
	 * Leidžia piešt ant viršaus
	 * @param e MainDraw, kuris bus piešiamas
	 * @param isFixed true: pieš ant viršaus visko, false pieš prieš fixed piešimą.
     */
	public static void addPaintOnTop(EndOfFrameTask e, boolean isFixed){
		if (e == null){ // neprides null.
			return;
		}
        if (instance.tops.contains(e)){
            return; // no duplicates.
        }
		instance.tops.add(e);
		instance.topsPosition.add(isFixed);
		if (Gdx.graphics != null && !Gdx.graphics.isContinuousRendering())
			Gdx.graphics.requestRendering();
	}

	public static boolean removeTopPaint(EndOfFrameTask e){
		for (int a= 0; a < instance.tops.size(); a++){
			if (instance.tops.get(a) == e){
				instance.topsPosition.remove(a);
				instance.tops.remove(a);
				return true;
			}
		}
		return false;
	}

	public void handle(){
		boolean request = false;
		for (int a = 0; a < tops.size(); a++){
			if (!topsPosition.get(a)) {
				tops.get(a).tick();
				request = true;
			}
		}
		if (!Gdx.graphics.isContinuousRendering() && request)
			Gdx.graphics.requestRendering();
	}

	public void fixHandle(){
		boolean request = false;
		for (int a = 0; a < tops.size(); a++){
			if (topsPosition.get(a)) {
				tops.get(a).tick();
				request = true;
			}
		}
		if (!Gdx.graphics.isContinuousRendering() && request)
			Gdx.graphics.requestRendering();
	}

	/** Pašalins visus draw ir inputs. */
	public static void release(){
		release(userDrop);
	}

	public void formChange(){
		release(formChangeDrop);
	}

	static void release(int reason){
		instance.inputs.clear(); // inputs betkokiu atveju šalina. salinam pirmus, jei kartais tai surista su main draw tai convienent ji grazint.
		synchronized (instance.tops) {
			for (int a = instance.tops.size() - 1; a >= 0; a--) {
				if (!instance.tops.get(a).shouldKeep(reason)) { // pašalins tik tuos, kurie grąžina false.
					instance.tops.remove(a);
					instance.topsPosition.remove(a);
				}
			}
		}
	}
}
