package com.brian.ads.utils;

public class FlowUtils {
    public static final String KEY_COMPLETE_LFO = "key_complete_lfo";
    public static final String KEY_COMPLETE_ONBOARD = "key_complete_onboard";
    public static final String KEY_SESSION_2 = "key_session_2";

    public static void setSession2() {
        SharePreferUtils.putBoolean(KEY_SESSION_2, true);
    }

    public static boolean isSession2() {
        return SharePreferUtils.getBoolean(KEY_SESSION_2, false);
    }

    public static void setCompleteLFO() {
        SharePreferUtils.putBoolean(KEY_COMPLETE_LFO, true);
    }

    public static boolean getCompleteLFO() {
        return SharePreferUtils.getBoolean(KEY_COMPLETE_LFO, false);
    }

    public static void setCompleteOnboard() {
        SharePreferUtils.putBoolean(KEY_COMPLETE_ONBOARD, true);
    }

    public static boolean getCompleteOnboard() {
        return SharePreferUtils.getBoolean(KEY_COMPLETE_ONBOARD, false);
    }
}
