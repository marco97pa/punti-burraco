package com.marco97pa.puntiburraco;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewAnimationUtils;
import android.view.VelocityTracker;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.marco97pa.puntiburraco.ui.EdgeToEdgeUi;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class ShareResultActivity extends AppCompatActivity {
private TextView name1, name2, name3, score1, score2, score3;
boolean diRitornoDaCondivisione;
int selection;
private LinearLayout root;
private BottomSheetBehavior bottomSheetBehavior;
private ExtendedFloatingActionButton fab;
private FirebaseAnalytics mFirebaseAnalytics;

    // Backgrounds cycled through by swiping, in order.
    private static final int[] BACKGROUND_DRAWABLES = {
            R.drawable.gradient_1, R.drawable.gradient_2, R.drawable.gradient_3,
            R.drawable.gradient_4, R.drawable.gradient_5, R.drawable.gradient_6 };
    private float swipeStartX;
    private VelocityTracker velocityTracker;
    private ValueAnimator offsetAnimator;
    private GradientStripDrawable gradientStrip;

    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdgeUi.enable(this);

        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT); //lock rotation to portrait
        setContentView(R.layout.activity_share_result);
        EdgeToEdgeUi.applyInsets(findViewById(R.id.share_root));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            Window w = getWindow(); // in Activity's onCreate() for instance

            w.setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
        }

        final LinearLayout bottomSheet = (LinearLayout) findViewById(R.id.bottom_sheet_share);

        bottomSheetBehavior = BottomSheetBehavior.from(findViewById(R.id.bottom_sheet_share));
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

        root = (LinearLayout) findViewById(R.id.rootLayout);
        fab = (ExtendedFloatingActionButton) findViewById(R.id.fab);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets systemBarInsets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Apply padding to the root view to account for system bars
            v.setPadding(systemBarInsets.left, systemBarInsets.top, systemBarInsets.right, systemBarInsets.bottom);

            ViewGroup.MarginLayoutParams fabParams = (ViewGroup.MarginLayoutParams) fab.getLayoutParams();
            // Assuming 16dp base margin, convert to pixels
            int fabBaseMarginPx = (int) (16 * getResources().getDisplayMetrics().density);
            fabParams.bottomMargin = systemBarInsets.bottom + fabBaseMarginPx;
            fab.setLayoutParams(fabParams);

            // Apply bottom padding to the BottomSheet's content area
            // This ensures that when the BottomSheet is expanded, its content is above the navigation bar.
            if (bottomSheet != null) { // or bottomSheetContentContainer
                bottomSheet.setPadding(
                        bottomSheet.getPaddingLeft(),
                        bottomSheet.getPaddingTop(),
                        bottomSheet.getPaddingRight(),
                        systemBarInsets.bottom // Add the navigation bar height as bottom padding
                );
            }

            return WindowInsetsCompat.CONSUMED;
        });

        name1 = (TextView) findViewById(R.id.name1);
        name2 = (TextView) findViewById(R.id.name2);
        name3 = (TextView) findViewById(R.id.name3);
        score1 = (TextView) findViewById(R.id.score1);
        score2 = (TextView) findViewById(R.id.score2);
        score3 = (TextView) findViewById(R.id.score3);

        Intent intent = getIntent();
        String s_name1 = intent.getStringExtra("name1");
        String s_name2 = intent.getStringExtra("name2");
        String s_name3 = intent.getStringExtra("name3");
        String s_score1 = Integer.toString(intent.getIntExtra("score1",0));
        String s_score2 = Integer.toString(intent.getIntExtra("score2",0));
        String s_score3 = Integer.toString(intent.getIntExtra("score3",0));

        name1.setText(s_name1);
        name2.setText(s_name2);
        score1.setText(s_score1);
        score2.setText(s_score2);
        if(s_name3 != null){
            name3.setText(s_name3);
            score3.setText(s_score3);
        }
        else{
            name3.setVisibility(View.GONE);
            score3.setVisibility(View.GONE);
        }

        //Set background based on user selection

        //Background is a "strip" of gradients that scrolls horizontally,
        //so swipes can show two gradients side by side.
        gradientStrip = new GradientStripDrawable(this);
        root.setBackground(gradientStrip);
        selection = 0;
        changeBackground();
        /* Drag/swipe on rootView scrolls the background like a strip of
         * wallpaper: the gradient edge follows the finger 1:1 while dragging
         * and, on release, keeps sliding linearly to the next/previous
         * gradient (or slides back). Background changes only when the
         * BottomSheet is closed; touching while it is open just dismisses it.
         */
        root.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (velocityTracker == null) {
                    velocityTracker = VelocityTracker.obtain();
                }
                velocityTracker.addMovement(event);
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        velocityTracker.clear();
                        swipeStartX = event.getRawX();
                        if (bottomSheetBehavior.getState() != BottomSheetBehavior.STATE_HIDDEN) {
                            //if is open, hide BottomSheet and show Fab button, but don't change background
                            fab_show();
                            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
                            cancelBackgroundAnimation();
                            gradientStrip.setOffset(0f);
                            root.invalidate();
                        }
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (bottomSheetBehavior.getState() == BottomSheetBehavior.STATE_HIDDEN) {
                            //The background scrolls 1:1 with the finger: its edge
                            //follows the swipe exactly, no damping, no card movement.
                            cancelBackgroundAnimation();
                            float offset = event.getRawX() - swipeStartX;
                            float width = v.getWidth();
                            gradientStrip.setOffset(Math.max(-width, Math.min(width, offset)));
                            root.invalidate();
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        velocityTracker.computeCurrentVelocity(1000);
                        settleBackgroundSwipe(velocityTracker.getXVelocity());
                        return true;
                    default:
                        return false;
                }
            }
        });

        //Set Facebook and Instagram text
        TextView facebook_text = (TextView) findViewById(R.id.bottom_sheet_share_facebook_text);
        facebook_text.setText(String.format(getString(R.string.stories), getString(R.string.facebook)));
        TextView instagram_text = (TextView) findViewById(R.id.bottom_sheet_share_instagram_text);
        instagram_text.setText(String.format(getString(R.string.stories), getString(R.string.instagram)));

        //BUTTONS
        //fab
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                fab.setVisibility(View.INVISIBLE);
            }
        });

        //instagram
        LinearLayout instagram = (LinearLayout) findViewById(R.id.bottom_sheet_share_instagram);
        instagram.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheet.setVisibility(View.GONE); //hide BottomSheet without animations (to boost performance)
                shareOnInstagram();
            }
        });

        //facebook
        LinearLayout facebook = (LinearLayout) findViewById(R.id.bottom_sheet_share_facebook);
        facebook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheet.setVisibility(View.GONE); //hide BottomSheet without animations (to boost performance)
                shareOnFacebook();
            }
        });

        //whatsapp
        LinearLayout whatsapp = (LinearLayout) findViewById(R.id.bottom_sheet_share_whatsapp);
        whatsapp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheet.setVisibility(View.GONE); //hide BottomSheet without animations (to boost performance)
                shareOnWhatsapp();
            }
        });

        //share
        LinearLayout btn = (LinearLayout) findViewById(R.id.bottom_sheet_share_others);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheet.setVisibility(View.GONE); //hide BottomSheet without animations (to boost performance)
                shareOnOtherApps();
            }
        });
        ;

        //Activity started
        diRitornoDaCondivisione = false;

        //Display hint
        Toast toast = Toast.makeText(this,getString(R.string.change_background_hint), Toast.LENGTH_LONG);
        toast.setGravity(Gravity.CENTER, 0, 0);
        toast.show();

        // Obtain the FirebaseAnalytics instance.
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);

    }

    public void onResume() {
        super.onResume();
        //Close after sharing
        if(diRitornoDaCondivisione) {
            finish();
        }

    }

    public void changeBackground(){
        gradientStrip.setCurrent(selection);
        gradientStrip.setOffset(0f);
        root.invalidate();
    }

    private void cancelBackgroundAnimation() {
        if (offsetAnimator != null && offsetAnimator.isRunning()) {
            offsetAnimator.cancel();
        }
    }

    /**
     * Linear settle of the gradient strip after the finger is released: the
     * strip keeps sliding in the swipe direction (same speed as the finger)
     * until the next/previous gradient fully covers the screen, or it slides
     * back to the resting gradient if the swipe was too short/slow.
     */
    private void settleBackgroundSwipe(float velocityX) {
        final int width = root.getWidth();
        if (width == 0) {
            gradientStrip.setOffset(0f);
            root.invalidate();
            return;
        }
        final float offset = gradientStrip.getOffset();
        final float threshold = width / 4f;
        final float velocityThreshold = 400f;
        int direction = 0; // -1: swipe left -> next background; 1: swipe right -> previous
        if (offset < -threshold || velocityX < -velocityThreshold) {
            direction = -1;
        } else if (offset > threshold || velocityX > velocityThreshold) {
            direction = 1;
        }

        cancelBackgroundAnimation();
        if (direction == 0) {
            //Not enough to change background: slide back to the resting place.
            offsetAnimator = ValueAnimator.ofFloat(offset, 0f);
            offsetAnimator.setDuration(Math.max(150, (long) (200 * Math.abs(offset) / width)));
            offsetAnimator.setInterpolator(new DecelerateInterpolator());
            offsetAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    gradientStrip.setOffset((Float) animation.getAnimatedValue());
                    root.invalidate();
                }
            });
            offsetAnimator.start();
            return;
        }

        final int dir = direction;
        //Continue in the SAME direction as the finger (negative = strip moves left).
        final float end = dir * width;
        final int target = (selection + (dir < 0 ? 1 : BACKGROUND_DRAWABLES.length - 1)) % BACKGROUND_DRAWABLES.length;
        offsetAnimator = ValueAnimator.ofFloat(offset, end);
        //Constant-speed feel: only the remaining distance is animated.
        offsetAnimator.setDuration(Math.max(120, (long) (240 * (width - Math.abs(offset)) / width)));
        offsetAnimator.setInterpolator(new LinearInterpolator());
        offsetAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                gradientStrip.setOffset((Float) animation.getAnimatedValue());
                root.invalidate();
            }
        });
        offsetAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                //Swapping the current gradient and resetting the offset shows
                //exactly the same frame the animation ended on: seamless.
                selection = target;
                gradientStrip.setCurrent(target);
                gradientStrip.setOffset(0f);
                root.invalidate();
            }
        });
        offsetAnimator.start();
    }

    /**
     * Drawable that renders the backgrounds as a horizontal strip of gradients
     * (current + neighbours) shifted by a pixel offset, so the background edge
     * can follow the finger during a swipe like a rolling wallpaper.
     */
    private class GradientStripDrawable extends Drawable {
        private final Drawable[] strips = new Drawable[BACKGROUND_DRAWABLES.length];
        private int current = 0;
        private float offset = 0f;

        GradientStripDrawable(Context ctx) {
            for (int i = 0; i < strips.length; i++) {
                strips[i] = ctx.getDrawable(BACKGROUND_DRAWABLES[i]);
            }
        }

        void setCurrent(int index) {
            current = ((index % strips.length) + strips.length) % strips.length;
        }

        void setOffset(float px) {
            offset = px;
        }

        float getOffset() {
            return offset;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            final int w = b.width();
            final int h = b.height();
            if (w == 0 || h == 0 || strips[current] == null) {
                return;
            }
            final int ox = Math.round(offset);
            final int prev = (current - 1 + strips.length) % strips.length;
            final int next = (current + 1) % strips.length;
            if (offset < 0) {
                //Swipe left: the next gradient is entering from the right.
                strips[current].setBounds(ox, 0, ox + w, h);
                strips[next].setBounds(ox + w, 0, ox + 2 * w, h);
                strips[current].draw(canvas);
                strips[next].draw(canvas);
            } else if (offset > 0) {
                //Swipe right: the previous gradient is entering from the left.
                strips[prev].setBounds(ox - w, 0, ox, h);
                strips[current].setBounds(ox, 0, ox + w, h);
                strips[prev].draw(canvas);
                strips[current].draw(canvas);
            } else {
                strips[current].setBounds(0, 0, w, h);
                strips[current].draw(canvas);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            //Not needed: gradients are always drawn opaque.
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            //Not needed.
        }

        @Override
        public int getOpacity() {
            return PixelFormat.OPAQUE;
        }
    }

    public void shareOnOtherApps(){
        Uri image = takeScreenshot(this);

        //add event to Firebase
        Bundle bundle = new Bundle();
        bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Other apps");
        mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SHARE, bundle);

        //Share
        Intent share = new Intent(Intent.ACTION_SEND);
        // set flag to give temporary permission to external app to use your FileProvider
        share.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        // set the file type
        share.setType("image/jpeg");
        share.putExtra(Intent.EXTRA_STREAM, image);
        startActivity(Intent.createChooser(share, getString(R.string.action_share)));
    }

    public void shareOnFacebook(){
        try{
            // Define image asset URI and attribution link URL
            Uri backgroundAssetUri = takeScreenshot(this);
            String attributionLinkUrl = getString(R.string.link);

            // Instantiate implicit intent with ADD_TO_STORY action,
            // background asset, and attribution link
            Intent intent = new Intent("com.facebook.stories.ADD_TO_STORY");
            intent.setDataAndType(backgroundAssetUri, "image/jpeg");
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.putExtra("content_url", attributionLinkUrl);

            // Instantiate activity and verify it will resolve implicit intent
            Activity activity = this;

            //add event to Firebase
            Bundle bundle = new Bundle();
            bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, getString(R.string.facebook));
            mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SHARE, bundle);

            activity.startActivityForResult(intent, 0);

        } catch (android.content.ActivityNotFoundException ex) {
            //Show alert if app is not installed
            Toast toast = Toast.makeText(this,String.format(getString(R.string.app_not_installed), getString(R.string.facebook)), Toast.LENGTH_LONG);
            toast.show();
            finish();

        } catch (NullPointerException e){
            //Show alert if Uri is null
            Toast toast = Toast.makeText(this,getString(R.string.error), Toast.LENGTH_LONG);
            toast.show();
            finish();
        }
    }

    public void shareOnInstagram(){
        try{
            // Define image asset URI and attribution link URL
            Uri backgroundAssetUri = takeScreenshot(this);
            String attributionLinkUrl = getString(R.string.link);

            // Instantiate implicit intent with ADD_TO_STORY action,
            // background asset, and attribution link
            Intent intent = new Intent("com.instagram.share.ADD_TO_STORY");
            intent.setDataAndType(backgroundAssetUri, "image/jpeg");
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.putExtra("content_url", attributionLinkUrl);

            // Instantiate activity and verify it will resolve implicit intent
            Activity activity = this;


            //add event to Firebase
            Bundle bundle = new Bundle();
            bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, getString(R.string.instagram));
            mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SHARE, bundle);

            activity.startActivityForResult(intent, 0);

        } catch (android.content.ActivityNotFoundException ex) {
            //Show alert if app is not installed
            Toast toast = Toast.makeText(this,String.format(getString(R.string.app_not_installed), getString(R.string.instagram)), Toast.LENGTH_LONG);
            toast.show();
            finish();

        } catch (NullPointerException e){
            //Show alert if Uri is null
            Toast toast = Toast.makeText(this,getString(R.string.error), Toast.LENGTH_LONG);
            toast.show();
            finish();
        }
    }

    public void shareOnWhatsapp(){
        try{
            //Define image asset URI and text
            Uri backgroundAssetUri = takeScreenshot(this);
            String text = String.format(getString(R.string.share_message), getString(R.string.app_name), getString(R.string.link));

            //Define intent
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, text);
            sendIntent.putExtra(Intent.EXTRA_STREAM, backgroundAssetUri);
            sendIntent.setType("image/jpeg");
            sendIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            sendIntent.setPackage("com.whatsapp");

            Activity activity = this;

            //add event to Firebase
            Bundle bundle = new Bundle();
            bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, getString(R.string.whatsapp));
            mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SHARE, bundle);

            //start intent
            activity.startActivity(sendIntent);

        } catch (android.content.ActivityNotFoundException ex) {
            //Show alert if app is not installed
            Toast toast = Toast.makeText(this,String.format(getString(R.string.app_not_installed), getString(R.string.whatsapp)), Toast.LENGTH_LONG);
            toast.show();
            finish();
        } catch (NullPointerException e){
            //Show alert if Uri is null
            Toast toast = Toast.makeText(this,getString(R.string.error), Toast.LENGTH_LONG);
            toast.show();
            finish();
        }
    }

    /**
     * TAKE SCREENSHOT
     * This method hides the BottomSheetDialog then
     * A screenshot of the app will be taken, saved in memory
     */
    public Uri takeScreenshot(Context context) throws NullPointerException{
        //First hide the ControllerView
        BottomSheetBehavior bottomSheetBehavior = BottomSheetBehavior.from(findViewById(R.id.bottom_sheet_share));;
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
        diRitornoDaCondivisione = true;

        //Then Take screenshot
        View v = getWindow().getDecorView().getRootView();
        v.setDrawingCacheEnabled(true);
        v.buildDrawingCache(true);
        Bitmap bmp = Bitmap.createBitmap(v.getDrawingCache());
        v.setDrawingCacheEnabled(false);

        //and save as JPG
        Uri jpg = saveImage(bmp, context);
        if(jpg == null){
            throw new NullPointerException("Image screenshot not saved");
        }

        return jpg;
    }

    private Uri saveImage(Bitmap bitmap, Context context){

        Uri uri = null;
        String filename = "Score_"+ System.currentTimeMillis() + ".jpg";

        try{
            File file = new File (context.getFilesDir(), filename);
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.flush();
            fos.close();
            // generate URI, I defined authority as the application ID in the Manifest, the last param is file I want to open
            uri = FileProvider.getUriForFile(this, BuildConfig.APPLICATION_ID, file);
        }catch(Exception e){
            Log.e("saveScreenshot" , e.toString());
        }

        return uri;
    }

    public void fab_show(){
        // previously invisible view
        View fab = findViewById(R.id.fab);
        // Check if the runtime version is at least Lollipop
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // get the center for the clipping circle
            int cx = fab.getWidth() / 2;
            int cy = fab.getHeight() / 2;

            // get the final radius for the clipping circle
            float finalRadius = (float) Math.hypot(cx, cy);

            // create the animator for this view (the start radius is zero)
            Animator anim = ViewAnimationUtils.createCircularReveal(fab, cx, cy, 0f, finalRadius);

            // make the view visible and start the animation
            fab.setVisibility(View.VISIBLE);
            anim.start();
        } else {
            // set the view to invisible without a circular reveal animation below Lollipop
            fab.setVisibility(View.INVISIBLE);
        }
    }


    /**
     * Helper to listen for insets on any view and invoke a callback
     */
    private void applyWindowInsets(View view, InsetCallback callback) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            callback.onApply(windowInsets);
            return windowInsets;
        });
    }


    /**
     * Functional interface for inset callbacks
     */
    private interface InsetCallback {
        void onApply(WindowInsetsCompat insets);
    }
}
