package local.thor.screenvolume;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;

/**
 * Sets the AYN Thor's bottom-screen volume (0 to 15) for Watch and Play and Focus Guard:
 * {@code getContentResolver().call(Uri.parse("content://local.thor.screenvolume"), "set", "7", null)}.
 *
 * AYN's firmware plays apps on the bottom screen at its own level, kept in a system setting of its own.
 * Android only lets apps that target API 22 or lower write such a setting, so this is a separate app
 * (an installed app cannot be moved back below API 23). Reading the setting needs no helper.
 */
public class VolumeProvider extends ContentProvider {
    private static final String KEY = "secondary_screen_volume_level";
    private static final int MAX = 15;

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        if (!"set".equals(method)) throw new IllegalArgumentException("Unknown method " + method);
        int level = Math.max(0, Math.min(MAX, Integer.parseInt(arg)));
        Bundle result = new Bundle();
        result.putBoolean("ok", Settings.System.putInt(getContext().getContentResolver(), KEY, level));
        return result;
    }

    @Override public boolean onCreate() { return true; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
