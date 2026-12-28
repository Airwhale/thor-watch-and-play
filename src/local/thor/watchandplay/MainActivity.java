package local.thor.watchandplay;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Puts a video app on one of the Thor's screens and ES-DE on the other.
 *
 * ES-DE opens each game on the screen it is on itself (the RetroArch launcher in Android Home does the
 * same), so moving ES-DE is enough to choose where games appear. The video app is started first and ES-DE
 * last, because Android gives the controller to the screen that was started or touched last.
 */
public class MainActivity extends Activity {
    private static final String TAG = "ThorWatchAndPlay";
    private static final String ESDE = "org.es_de.frontend";
    private static final String COMPANION = "com.esde.companion";
    private static final String[] VIDEO_APPS = {
            "com.google.android.youtube", "com.netflix.mediaclient", "com.amazon.avod.thirdpartyclient",
            "com.disney.disneyplus", "com.cbs.app", "com.hulu.plus", "com.wbd.stream", "com.hbo.hbonow", "com.plexapp.android",
            "tv.twitch.android.app", "org.videolan.vlc", "com.crunchyroll.crunchyroid", "com.apple.atve.androidtv.appletv",
            "com.google.android.youtube.tv", "com.android.chrome"};
    /** Shown dimmed while not installed; choosing one opens its Play Store page. */
    private static final String[][] OFFERED = {
            {"com.disney.disneyplus", "Disney+"}, {"com.cbs.app", "Paramount+"}, {"com.amazon.avod.thirdpartyclient", "Prime Video"}};

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<View> tiles = new ArrayList<>();
    private final List<VolumeSlider> sliders = new ArrayList<>();
    private SharedPreferences prefs;
    private String video;
    private List<String> shown = new ArrayList<>();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        build();
        handle(getIntent());
    }

    /** Coming back from the Play Store: show newly installed apps as normal tiles. */
    @Override
    protected void onResume() {
        super.onResume();
        if (!installed().equals(shown)) build();
        for (VolumeSlider s : sliders) s.refresh();
    }

    private List<String> installed() {
        List<String> found = new ArrayList<>();
        for (String p : VIDEO_APPS) if (getPackageManager().getLaunchIntentForPackage(p) != null) found.add(p);
        return found;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handle(intent);
    }

    /** adb or shortcut: --es layout game_top|game_bottom|normal [--es video package]. */
    private void handle(Intent i) {
        String layout = i == null ? null : i.getStringExtra("layout");
        if (layout == null) return;
        if (i.hasExtra("video")) video = i.getStringExtra("video");
        start(layout);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private StateListDrawable card(int color, boolean selected) {
        StateListDrawable s = new StateListDrawable();
        GradientDrawable on = new GradientDrawable();
        on.setColor(color);
        on.setCornerRadius(dp(14));
        on.setStroke(dp(3), Color.WHITE);
        GradientDrawable off = new GradientDrawable();
        off.setColor(color);
        off.setCornerRadius(dp(14));
        off.setStroke(dp(3), selected ? 0xFF7FB8DE : 0x00000000);
        s.addState(new int[]{android.R.attr.state_focused}, on);
        s.addState(new int[]{android.R.attr.state_pressed}, on);
        s.addState(new int[]{}, off);
        return s;
    }

    private TextView text(String t, int sp, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(color);
        if (bold) v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        return v;
    }

    private void build() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(28), dp(8), dp(28), dp(6));
        col.addView(text("Watch and Play", 22, Color.WHITE, true));
        col.addView(text("Pick what to watch, then where the game goes.", 15, 0xFFB8C4CE, false));

        LinearLayout row = new LinearLayout(this);
        row.setPadding(0, dp(8), 0, dp(10));
        final PackageManager pm = getPackageManager();
        final List<String> found = installed();
        shown = found;
        tiles.clear();
        video = prefs.getString("video", found.isEmpty() ? null : found.get(0));
        if (!found.contains(video) && !found.isEmpty()) video = found.get(0);
        for (final String p : found) {
            final LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER);
            tile.setFocusable(true);
            tile.setClickable(true);
            tile.setTag(p);
            tile.setPadding(dp(10), dp(10), dp(10), dp(8));
            ImageView icon = new ImageView(this);
            String label = p;
            try {
                icon.setImageDrawable(pm.getApplicationIcon(p));
                label = pm.getApplicationLabel(pm.getApplicationInfo(p, 0)).toString();
            } catch (PackageManager.NameNotFoundException ignored) {
            }
            tile.addView(icon, new LinearLayout.LayoutParams(dp(52), dp(52)));
            TextView name = text(label, 12, Color.WHITE, false);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(1);
            tile.addView(name);
            tile.setContentDescription(label);
            tile.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    video = p;
                    prefs.edit().putString("video", p).apply();
                    paintTiles();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(96), LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(dp(10));
            row.addView(tile, lp);
            tiles.add(tile);
        }
        for (final String[] app : OFFERED) if (!found.contains(app[0])) row.addView(storeTile(app[0], app[1]));
        android.widget.HorizontalScrollView hs = new android.widget.HorizontalScrollView(this);
        hs.addView(row);
        col.addView(hs);

        col.addView(choice("Game on top, video below", "Best for most games. The bottom screen shows the video.", 0xFF24507A, "game_top"));
        col.addView(choice("Video on top, game below", "Best for Game Boy, Game Gear and other small-screen games.", 0xFF2F5D46, "game_bottom"));
        View normal = choice("Back to normal", "ES-DE on top, ES-DE Companion below.", 0xFF3A4450, "normal");
        sliders.clear();
        if (VolumeSlider.available(this)) {
            LinearLayout volumes = new LinearLayout(this);
            volumes.setOrientation(LinearLayout.VERTICAL); // stacked, so the D-pad reaches both
            volumes.setPadding(0, 0, 0, dp(6));
            addSlider(volumes, "Top screen", false);
            addSlider(volumes, "Bottom screen", true);
            col.addView(volumes);
        }
        col.addView(normal);
        paintTiles();

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFF12181F);
        sv.setFillViewport(true);
        sv.addView(col);
        setContentView(sv);
    }

    private void addSlider(LinearLayout row, String label, boolean bottom) {
        VolumeSlider s = new VolumeSlider(this, label, bottom, null);
        s.setPadding(dp(18), 0, dp(18), 0);
        sliders.add(s);
        row.addView(s, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private View storeTile(final String pkg, final String label) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setFocusable(true);
        tile.setClickable(true);
        tile.setPadding(dp(10), dp(10), dp(10), dp(8));
        tile.setBackground(card(0xFF182028, false));
        TextView get = text("Get", 15, 0xFFB8C4CE, true);
        get.setGravity(Gravity.CENTER);
        GradientDrawable ring = new GradientDrawable();
        ring.setColor(0xFF24303B);
        ring.setCornerRadius(dp(26));
        get.setBackground(ring);
        tile.addView(get, new LinearLayout.LayoutParams(dp(52), dp(52)));
        TextView name = text(label, 12, 0xFFB8C4CE, false);
        name.setGravity(Gravity.CENTER);
        name.setMaxLines(1);
        tile.addView(name);
        tile.setContentDescription("Get " + label + " from the Play Store");
        tile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("market://details?id=" + pkg)));
                } catch (Exception e) {
                    Log.e(TAG, "no store for " + pkg, e);
                    Toast.makeText(MainActivity.this, "The Play Store could not be opened.", Toast.LENGTH_LONG).show();
                }
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(96), LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(10));
        tile.setLayoutParams(lp);
        return tile;
    }

    private View choice(String title, String about, int color, final String layout) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(8), dp(18), dp(8));
        c.setFocusable(true);
        c.setClickable(true);
        c.setBackground(card(color, false));
        c.addView(text(title, 19, Color.WHITE, true));
        c.addView(text(about, 14, 0xFFD5DEE6, false));
        c.setContentDescription(title);
        c.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                start(layout);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        c.setLayoutParams(lp);
        return c;
    }

    private void paintTiles() {
        for (View t : tiles) t.setBackground(card(0xFF1E2731, t.getTag().equals(video)));
    }

    private int bottom() {
        DisplayManager dm = (DisplayManager) getSystemService(Context.DISPLAY_SERVICE);
        for (Display d : dm.getDisplays()) if (d.getDisplayId() != Display.DEFAULT_DISPLAY) return d.getDisplayId();
        return Display.DEFAULT_DISPLAY;
    }

    private void start(String layout) {
        final int top = Display.DEFAULT_DISPLAY, low = bottom();
        final String other = "normal".equals(layout) ? COMPANION : video;
        final int gameScreen = "game_bottom".equals(layout) ? low : top;
        final int otherScreen = gameScreen == top ? low : top;
        Log.i(TAG, layout + ": " + other + " on screen " + otherScreen + ", games on screen " + gameScreen);
        if (other == null || !open(other, otherScreen)) {
            Toast.makeText(this, "That app could not be opened.", Toast.LENGTH_LONG).show();
            return;
        }
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                open(ESDE, gameScreen);
                finish();
            }
        }, 1200);
    }

    private boolean open(String pkg, int display) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) return false;
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(i, ActivityOptions.makeBasic().setLaunchDisplayId(display).toBundle());
            return true;
        } catch (Exception e) {
            Log.e(TAG, "could not open " + pkg + " on screen " + display, e);
            return false;
        }
    }
}
