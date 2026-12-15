package com.nexion.launcher.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import java.util.UUID;

/** Gerenciamento local de perfil do launcher (sem login Google/Firebase). */
final class CariocaAccount {
    private static final String KEY_UID = "local_uid";
    private static final String KEY_NAME = "local_player_name";
    private final MainActivity activity;
    private final SharedPreferences prefs;
    private boolean migrationChecked;

    CariocaAccount(MainActivity a) {
        activity = a;
        prefs = a.getSharedPreferences("carioca_login_terms", 0);
    }

    boolean hasGoogleAccount() { return true; }

    String accountUid() {
        String uid = prefs.getString(KEY_UID, "");
        if (uid == null || uid.isEmpty()) {
            uid = "local_" + UUID.randomUUID().toString().replace("-", "");
            prefs.edit().putString(KEY_UID, uid).apply();
        }
        return uid;
    }

    boolean canEnter() { return true; }

    private boolean validName(String n) {
        return n != null && n.length() >= 3 && n.length() <= 20
            && n.matches("[A-Za-z]+_[A-Za-z]+")
            && !"Name_Surname".equalsIgnoreCase(n);
    }

    String playerName() {
        String n = prefs.getString(KEY_NAME, "");
        return validName(n) ? n : "";
    }

    boolean savePlayerName(String n) {
        return validName(n) && prefs.edit().putString(KEY_NAME, n).commit();
    }

    void migrateExistingPlayer(String legacyName) {
        if (migrationChecked) return;
        migrationChecked = true;
        if (playerName().isEmpty() && validName(legacyName)) {
            prefs.edit().putString(KEY_NAME, legacyName).commit();
        }
    }

    void show() {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        activity.onCariocaLoginReady();
    }

    boolean result(int request, int result, Intent data) { return false; }

    void changeAccount() {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        activity.onCariocaLoginReady();
    }

    void setVideoActive(boolean active) {}

    void close() {}
}
