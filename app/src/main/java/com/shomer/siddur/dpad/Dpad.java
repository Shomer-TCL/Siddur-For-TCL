package com.shomer.siddur.dpad;

import android.view.KeyEvent;

/** Small key helpers shared by the screens. */
public final class Dpad {

    private Dpad() {}

    /** Every key code the phone may send for the centre (OK) button. */
    public static boolean isOk(int keyCode) {
        return keyCode == KeyEvent.KEYCODE_DPAD_CENTER
            || keyCode == KeyEvent.KEYCODE_ENTER
            || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER;
    }

    /**
     * Left/Right as a page or section step: -1 for Left, +1 for Right, but
     * only on the first press. Repeats of a held key give 0, so holding the
     * d-pad never races through pages. Callers still consume the repeats.
     */
    public static int sideStep(KeyEvent event) {
        if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() != 0) return 0;
        if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT) return -1;
        if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_RIGHT) return 1;
        return 0;
    }
}
