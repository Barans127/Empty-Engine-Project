package com.engine.core;

public interface EndOfFrameTask {
    /** Called at the end of the frame. There are two separate frames - world frame and HUD frame.
     * On which frame it is called depends on if you added to world frame or HUD frame. */
	void tick(float delta);
	/** This will be called when som
	 * 0 - user drop, 1 - form change, 2 - pop up drop.
	 * @param reason what reason drop occurred. Can be pop up show up or close. Form change. User drop.
	 * @return false bus pašalintas iš sąrašo, true paliks sąraše.
	 **/
	boolean shouldKeep(int reason);
}
