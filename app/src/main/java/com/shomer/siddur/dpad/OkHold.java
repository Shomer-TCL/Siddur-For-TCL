package com.shomer.siddur.dpad;

import android.view.KeyEvent;

/**
 * OK pressed and released = click (on release); OK held = the screen's
 * second action for the focused row. Every OK down is claimed, so the
 * platform never also runs its own long press. After a hold that did
 * something, the release is swallowed so it does not click as well.
 */
public final class OkHold {

    public interface Target {
        void onOkClick();

        /** Returns false when this screen or row has nothing to do on a hold. */
        boolean onOkHold();
    }

    private boolean held;    // a hold ran an action: swallow the release
    private boolean holdSeen; // the hold was already offered once for this press
    private boolean down;     // the press began here (a stray release never clicks)

    /** Feed key events here; returns true for OK keys (always consumed). */
    public boolean onKey(KeyEvent event, Target target) {
        if (!Dpad.isOk(event.getKeyCode())) return false;
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (event.getRepeatCount() == 0) {
                held = false;
                holdSeen = false;
                down = true;
            } else if (!holdSeen) {
                holdSeen = true;
                held = target.onOkHold();
            }
            return true;
        }
        if (event.getAction() == KeyEvent.ACTION_UP) {
            boolean click = down && !held && !event.isCanceled();
            held = false;
            down = false;
            if (click) target.onOkClick();
        }
        return true;
    }
}
