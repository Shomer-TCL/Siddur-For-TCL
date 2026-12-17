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
    private KeyEvent press;
    private Object focus;

    public void reset() {
        press = null;
        focus = null;
        held = false;
        holdSeen = false;
    }

    /** Feed key events here; returns true for OK keys (always consumed). */
    public boolean onKey(KeyEvent event, Target target) {
        return onKey(event, target, target);
    }

    public boolean onKey(KeyEvent event, Target target, Object currentFocus) {
        if (!Dpad.isOk(event.getKeyCode())) return false;
        boolean matches = press != null && focus == currentFocus
                && press.getKeyCode() == event.getKeyCode()
                && press.getDeviceId() == event.getDeviceId()
                && press.getDownTime() == event.getDownTime();
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (event.getRepeatCount() == 0) {
                held = false;
                holdSeen = false;
                press = new KeyEvent(event);
                focus = currentFocus;
            } else if (matches && !holdSeen && !event.isCanceled()) {
                holdSeen = true;
                held = target.onOkHold();
            }
            return true;
        }
        if (event.getAction() == KeyEvent.ACTION_UP) {
            boolean click = matches && !held && !event.isCanceled();
            reset();
            if (click) target.onOkClick();
        }
        return true;
    }
}
