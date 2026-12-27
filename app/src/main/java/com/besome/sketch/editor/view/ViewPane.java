package com.besome.sketch.editor.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.NinePatch;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.NinePatchDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.CalendarView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.widget.ImageViewCompat;

import com.besome.sketch.beans.ImageBean;
import com.besome.sketch.beans.LayoutBean;
import com.besome.sketch.beans.ProjectResourceBean;
import com.besome.sketch.beans.ViewBean;
import com.besome.sketch.design.DesignActivity;
import com.besome.sketch.editor.manage.library.material3.Material3LibraryManager;
import com.besome.sketch.editor.view.item.ItemAdView;
import com.besome.sketch.editor.view.item.ItemBottomNavigationView;
import com.besome.sketch.editor.view.item.ItemButton;
import com.besome.sketch.editor.view.item.ItemCalendarView;
import com.besome.sketch.editor.view.item.ItemCardView;
import com.besome.sketch.editor.view.item.ItemCheckBox;
import com.besome.sketch.editor.view.item.ItemEditText;
import com.besome.sketch.editor.view.item.ItemFloatingActionButton;
import com.besome.sketch.editor.view.item.ItemHorizontalScrollView;
import com.besome.sketch.editor.view.item.ItemImageView;
import com.besome.sketch.editor.view.item.ItemLinearLayout;
import com.besome.sketch.editor.view.item.ItemListView;
import com.besome.sketch.editor.view.item.ItemMapView;
import com.besome.sketch.editor.view.item.ItemProgressBar;
import com.besome.sketch.editor.view.item.ItemRecyclerView;
import com.besome.sketch.editor.view.item.ItemRelativeLayout;
import com.besome.sketch.editor.view.item.ItemSearchView;
import com.besome.sketch.editor.view.item.ItemSeekBar;
import org.sketchware.daygreen.editor.view.SeekBarSliderHelper;
import org.sketchware.daygreen.editor.view.item.ItemBottomSheetDragHandleView;
import org.sketchware.daygreen.editor.view.item.ItemLoadingIndicator;
import org.sketchware.daygreen.editor.view.item.ItemMaterialDivider;
import org.sketchware.daygreen.editor.view.item.ItemMaterialProgressIndicator;
import org.sketchware.daygreen.editor.view.item.ItemMaterialSlider;
import com.besome.sketch.editor.view.item.ItemSignInButton;
import com.besome.sketch.editor.view.item.ItemSpinner;
import com.besome.sketch.editor.view.item.ItemSwitch;
import com.besome.sketch.editor.view.item.ItemTabLayout;
import com.besome.sketch.editor.view.item.ItemTextView;
import com.besome.sketch.editor.view.item.ItemVerticalScrollView;
import com.besome.sketch.editor.view.item.ItemWebView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.sketchware.daygreen.editor.view.item.ItemViewPager2;
import org.sketchware.daygreen.editor.view.item.ItemMaterialSwitch;

import a.a.a.Gx;
import a.a.a.kC;
import a.a.a.lC;
import a.a.a.wB;
import a.a.a.wq;
import a.a.a.yB;
import a.a.a.zB;
import org.sketchware.daygreen.preview.ItemCustomView;
import dev.aldi.sayuti.editor.view.item.ItemBadgeView;
import dev.aldi.sayuti.editor.view.item.ItemCircleImageView;
import dev.aldi.sayuti.editor.view.item.ItemCodeView;
import dev.aldi.sayuti.editor.view.item.ItemLottieAnimation;
import dev.aldi.sayuti.editor.view.item.ItemMaterialButton;
import dev.aldi.sayuti.editor.view.item.ItemOTPView;
import dev.aldi.sayuti.editor.view.item.ItemPatternLockView;
import dev.aldi.sayuti.editor.view.item.ItemViewPager;
import dev.aldi.sayuti.editor.view.item.ItemWaveSideBar;
import dev.aldi.sayuti.editor.view.item.ItemYoutubePlayer;
import extensions.anbui.daydream.viewbeans.beans.DayDreamViewBeans;
import mod.agus.jcoderz.beans.ViewBeans;
import mod.agus.jcoderz.editor.view.item.ItemAnalogClock;
import mod.agus.jcoderz.editor.view.item.ItemAutoCompleteTextView;
import mod.agus.jcoderz.editor.view.item.ItemDatePicker;
import mod.agus.jcoderz.editor.view.item.ItemDigitalClock;
import mod.agus.jcoderz.editor.view.item.ItemGridView;
import mod.agus.jcoderz.editor.view.item.ItemMultiAutoCompleteTextView;
import mod.agus.jcoderz.editor.view.item.ItemRadioButton;
import mod.agus.jcoderz.editor.view.item.ItemRatingBar;
import mod.agus.jcoderz.editor.view.item.ItemTimePicker;
import mod.agus.jcoderz.editor.view.item.ItemVideoView;
import mod.bobur.VectorDrawableLoader;
import mod.hey.studios.util.ProjectFile;
import pro.sketchware.R;
import pro.sketchware.activities.preview.DrawablePreviewRenderer;
import pro.sketchware.activities.resourceseditor.components.utils.ColorsEditorManager;
import pro.sketchware.activities.resourceseditor.components.utils.DimensEditorManager;
import pro.sketchware.activities.resourceseditor.components.utils.StringsEditorManager;
import pro.sketchware.managers.inject.InjectRootLayoutManager;
import pro.sketchware.utility.FilePathUtil;
import pro.sketchware.utility.FileUtil;
import pro.sketchware.utility.InjectAttributeHandler;
import pro.sketchware.utility.InvokeUtil;
import pro.sketchware.utility.PropertiesUtil;
import pro.sketchware.utility.ResourceUtil;
import pro.sketchware.utility.SvgUtils;
import pro.sketchware.utility.ThemeUtils;

public class ViewPane extends RelativeLayout {
    private final String stringsStart = "@string/";
    private final String dimensStart = "@dimen/";
    private Context context;
    private ViewGroup rootLayout;
    private int b = 99;
    private ArrayList<ViewInfo> viewInfos = new ArrayList<>();
    private ViewInfo viewInfo;
    private TextView highlightedTextView;
    private kC resourcesManager;
    private String sc_id;
    private SvgUtils svgUtils;
    private ColorsEditorManager colorsEditorManager;
    private final java.util.WeakHashMap<TextView, ColorStateList> defaultTextColors = new java.util.WeakHashMap<>();
    private final java.util.WeakHashMap<EditText, ColorStateList> defaultHintColors = new java.util.WeakHashMap<>();
    private Material3LibraryManager material3LibraryManager;
    private View.OnTouchListener itemTouchListener;

    public static final boolean PREVIEW_CARD_ANDROID_BACKGROUND = false;

    public void setItemTouchListener(View.OnTouchListener listener) {
        this.itemTouchListener = listener;
    }

    public ViewPane(Context context) {
        super(context);
    }

    public ViewPane(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    public void clearViews() {
        resetView(true);
        viewInfos = new ArrayList<>();
        if (rootLayout != null) {
            ((ScrollContainer) rootLayout).setChildScrollEnabled(true);
        }
    }

    public void setResourceManager(kC resourcesManager) {
        this.resourcesManager = resourcesManager;
    }

    private void initTextView() {
        highlightedTextView = new TextView(getContext());
        highlightedTextView.setBackgroundResource(R.drawable.highlight);
        highlightedTextView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        highlightedTextView.setVisibility(GONE);
    }

    public void clearViewPane() {
        if (rootLayout != null) {
            rootLayout.removeAllViews();
        }
        invalidate();
    }

    public void removeFabView() {
        View findViewWithTag = findViewWithTag("_fab");
        if (findViewWithTag == null) {
            return;
        }
        removeView(findViewWithTag);
    }

    public void removeView(ViewBean viewBean) {
        ViewGroup viewGroup = rootLayout.findViewWithTag(viewBean.parent);
        viewGroup.removeView(rootLayout.findViewWithTag(viewBean.id));
        if (viewGroup instanceof ScrollContainer) {
            ((ScrollContainer) viewGroup).reindexChildren();
        }
        invalidate();
    }

    public ItemView g(ViewBean viewBean) {
        View findViewWithTag;
        String preId = viewBean.preId;
        if (preId != null && !preId.isEmpty() && !preId.equals(viewBean.id)) {
            View preView = rootLayout.findViewWithTag(preId);
            if (preView != null) preView.setTag(viewBean.id);
            viewBean.preId = "";
        }
        if (viewBean.id.charAt(0) == '_') {
            findViewWithTag = findViewWithTag(viewBean.id);
        } else {
            findViewWithTag = rootLayout.findViewWithTag(viewBean.id);
        }
        boolean m3Enabled = SeekBarSliderHelper.isMaterial3Enabled(sc_id);
        boolean expressive = m3Enabled && SeekBarSliderHelper.isExpressiveTheme(sc_id);
        if (findViewWithTag != null && viewBean.type == ViewBean.VIEW_TYPE_WIDGET_SEEKBAR) {
            boolean wantSlider = m3Enabled && SeekBarSliderHelper.isSliderConvert(viewBean.convert);
            boolean isSlider = findViewWithTag instanceof ItemMaterialSlider;
            if (wantSlider != isSlider) {
                ItemView replaced = replaceItemView(findViewWithTag, viewBean);
                if (replaced != null) {
                    return replaced;
                }
            }
        }
        if (findViewWithTag != null && viewBean.type == ViewBean.VIEW_TYPE_WIDGET_PROGRESSBAR) {
            boolean wantLoading = expressive && SeekBarSliderHelper.isLoadingIndicatorConvert(viewBean.convert);
            boolean isLoading = findViewWithTag instanceof ItemLoadingIndicator;
            boolean wantIndicator = m3Enabled && !wantLoading && SeekBarSliderHelper.isProgressIndicatorConvert(viewBean.convert);
            boolean isIndicator = findViewWithTag instanceof ItemMaterialProgressIndicator;
            boolean wantCircular = SeekBarSliderHelper.isCircularProgressIndicator(viewBean.convert);
            boolean typeMismatch = wantLoading != isLoading
                    || wantIndicator != isIndicator
                    || (isIndicator && ((ItemMaterialProgressIndicator) findViewWithTag).isCircular() != wantCircular);
            if (typeMismatch) {
                ItemView replaced = replaceItemView(findViewWithTag, viewBean);
                if (replaced != null) {
                    return replaced;
                }
            }
        }
        if (findViewWithTag != null && viewBean.type == ViewBean.VIEW_TYPE_WIDGET_SWITCH) {
            boolean wantMaterial = m3Enabled && SeekBarSliderHelper.isMaterialSwitchConvert(viewBean.convert);
            boolean isMaterial = findViewWithTag instanceof ItemMaterialSwitch;
            if (wantMaterial != isMaterial) {
                ItemView replaced = replaceItemView(findViewWithTag, viewBean);
                if (replaced != null) {
                    return replaced;
                }
            }
        }
        updateItemView(findViewWithTag, viewBean);
        return (ItemView) findViewWithTag;
    }

    private ItemView replaceItemView(View oldView, ViewBean viewBean) {
        if (!(oldView.getParent() instanceof ViewGroup parent)) {
            return null;
        }
        int index = parent.indexOfChild(oldView);
        ViewGroup.LayoutParams lp = oldView.getLayoutParams();
        parent.removeViewAt(index);
        View replacement = createItemView(viewBean);
        if (lp != null) {
            replacement.setLayoutParams(lp);
        }
        if (itemTouchListener != null) {
            replacement.setOnTouchListener(itemTouchListener);
        }
        parent.addView(replacement, index);
        return (ItemView) replacement;
    }

    public ItemView d(ViewBean viewBean) {
        View findViewWithTag = rootLayout.findViewWithTag(viewBean.id);
        if (viewBean.id.charAt(0) == '_') {
            findViewWithTag = findViewWithTag(viewBean.id);
        }
        String str = viewBean.preParent;
        if (str != null && !str.isEmpty() && !viewBean.parent.equals(viewBean.preParent)) {
            ViewGroup viewGroup = rootLayout.findViewWithTag(viewBean.preParent);
            viewGroup.removeView(findViewWithTag);
            ((ScrollContainer) viewGroup).reindexChildren();
            addViewAndUpdateIndex(findViewWithTag);
        } else if (viewBean.index != viewBean.preIndex) {
            ((ViewGroup) rootLayout.findViewWithTag(viewBean.parent)).removeView(findViewWithTag);
            addViewAndUpdateIndex(findViewWithTag);
        }
        viewBean.preId = "";
        viewBean.preIndex = -1;
        viewBean.preParent = "";
        viewBean.preParentType = -1;
        findViewWithTag.setVisibility(VISIBLE);
        return (ItemView) findViewWithTag;
    }

    public void initialize(String sc_id, boolean isPreviewMode) {
        this.sc_id = sc_id;
        material3LibraryManager = new Material3LibraryManager(getContext(), sc_id);
        colorsEditorManager = new ColorsEditorManager(sc_id);
        int viewEditorThemeOverlay = material3LibraryManager.getViewEditorThemeOverlay();
        context = new ContextThemeWrapper(getContext(), viewEditorThemeOverlay);
        svgUtils = new SvgUtils(context);
        svgUtils.initImageLoader();
        if (viewEditorThemeOverlay == R.style.ThemeOverlay_SketchwarePro_ViewEditor) {
            setBackgroundColor(Color.WHITE);
        } else if (isPreviewMode) {
            setBackgroundColor(ThemeUtils.getColor(context, R.attr.colorSurface));
        } else {
            setBackground(AppCompatResources.getDrawable(context, R.drawable.bg_view_pane));
        }
        initTextView();
    }

    public void addRootLayout(ViewBean viewBean) {
        viewInfo = null;
        if (rootLayout != null) {
            if (rootLayout instanceof ItemLinearLayout linearLayout) {
                a(viewBean, linearLayout);
            } else {
                addDroppableForViewGroup(viewBean, rootLayout);
            }
            ((ScrollContainer) rootLayout).setChildScrollEnabled(false);
        }
    }

    private int calculateViewDepth(View view) {
        View currentView = view;
        int depth = 0;
        while (currentView != null && currentView != rootLayout) {
            depth++;
            currentView = (View) currentView.getParent();
        }
        return depth * 2;
    }

    public View createItemView(ViewBean viewBean) {
        if (viewBean.type == ViewBean.VIEW_TYPE_LAYOUT_LINEAR && !isBuiltInLinearLayout(viewBean.convert)) {
            View customItem = new ItemCustomView(context, null, viewBean, null, sc_id, false);
            customItem.setId(++b);
            customItem.setTag(viewBean.id);
            ((ItemView) customItem).setBean(viewBean);
            updateItemView(customItem, viewBean);
            return customItem;
        }

        View item = switch (viewBean.type) {
            case ViewBean.VIEW_TYPE_LAYOUT_LINEAR,
                 ViewBeans.VIEW_TYPE_LAYOUT_COLLAPSINGTOOLBARLAYOUT,
                 ViewBeans.VIEW_TYPE_LAYOUT_TEXTINPUTLAYOUT,
                 ViewBeans.VIEW_TYPE_LAYOUT_SWIPEREFRESHLAYOUT,
                 ViewBeans.VIEW_TYPE_LAYOUT_RADIOGROUP,
                 ViewBeans.VIEW_TYPE_LAYOUT_FRAMELAYOUT -> new ItemLinearLayout(context);
            case ViewBean.VIEW_TYPE_LAYOUT_RELATIVE -> new ItemRelativeLayout(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_CARDVIEW -> new ItemCardView(context);
            case ViewBean.VIEW_TYPE_LAYOUT_HSCROLLVIEW -> new ItemHorizontalScrollView(context);
            case ViewBean.VIEW_TYPE_WIDGET_BUTTON -> new ItemButton(context);
            case ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW -> new ItemTextView(context);
            case ViewBean.VIEW_TYPE_WIDGET_EDITTEXT -> new ItemEditText(context);
            case ViewBean.VIEW_TYPE_WIDGET_IMAGEVIEW -> new ItemImageView(context);
            case ViewBean.VIEW_TYPE_WIDGET_WEBVIEW -> new ItemWebView(context);
            case ViewBean.VIEW_TYPE_WIDGET_PROGRESSBAR -> {
                boolean m3 = SeekBarSliderHelper.isMaterial3Enabled(sc_id);
                if (m3 && SeekBarSliderHelper.isLoadingIndicatorConvert(viewBean.convert)
                        && SeekBarSliderHelper.isExpressiveTheme(sc_id)) {
                    yield new ItemLoadingIndicator(SeekBarSliderHelper.createThemedContext(context, sc_id));
                }
                if (m3 && SeekBarSliderHelper.isProgressIndicatorConvert(viewBean.convert)) {
                    yield new ItemMaterialProgressIndicator(
                            SeekBarSliderHelper.createThemedContext(context, sc_id),
                            SeekBarSliderHelper.isCircularProgressIndicator(viewBean.convert),
                            SeekBarSliderHelper.isExpressiveTheme(sc_id));
                }
                yield new ItemProgressBar(context);
            }
            case ViewBean.VIEW_TYPE_WIDGET_LISTVIEW -> new ItemListView(context);
            case ViewBean.VIEW_TYPE_WIDGET_SPINNER -> new ItemSpinner(context);
            case ViewBean.VIEW_TYPE_WIDGET_CHECKBOX -> new ItemCheckBox(context);
            case ViewBean.VIEW_TYPE_LAYOUT_VSCROLLVIEW -> new ItemVerticalScrollView(context);
            case ViewBean.VIEW_TYPE_WIDGET_SWITCH -> (SeekBarSliderHelper.isMaterial3Enabled(sc_id)
                    && SeekBarSliderHelper.isMaterialSwitchConvert(viewBean.convert))
                    ? new ItemMaterialSwitch(SeekBarSliderHelper.createThemedContext(context, sc_id))
                    : new ItemSwitch(context);
            case ViewBean.VIEW_TYPE_WIDGET_SEEKBAR -> (SeekBarSliderHelper.isMaterial3Enabled(sc_id)
                    && SeekBarSliderHelper.isSliderConvert(viewBean.convert))
                    ? new ItemMaterialSlider(
                            SeekBarSliderHelper.createThemedContext(context, sc_id),
                            SeekBarSliderHelper.isExpressiveTheme(sc_id))
                    : new ItemSeekBar(context);
            case ViewBean.VIEW_TYPE_WIDGET_CALENDARVIEW -> new ItemCalendarView(context);
            case ViewBean.VIEW_TYPE_WIDGET_ADVIEW -> new ItemAdView(context);
            case ViewBean.VIEW_TYPE_WIDGET_MAPVIEW -> new ItemMapView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_RADIOBUTTON -> new ItemRadioButton(context);
            case ViewBeans.VIEW_TYPE_WIDGET_RATINGBAR -> new ItemRatingBar(context);
            case ViewBeans.VIEW_TYPE_WIDGET_VIDEOVIEW -> new ItemVideoView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_SEARCHVIEW -> new ItemSearchView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_AUTOCOMPLETETEXTVIEW -> new ItemAutoCompleteTextView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_MULTIAUTOCOMPLETETEXTVIEW -> new ItemMultiAutoCompleteTextView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_GRIDVIEW -> new ItemGridView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_ANALOGCLOCK -> new ItemAnalogClock(context);
            case ViewBeans.VIEW_TYPE_WIDGET_DATEPICKER -> new ItemDatePicker(context);
            case ViewBeans.VIEW_TYPE_WIDGET_TIMEPICKER -> new ItemTimePicker(context);
            case ViewBeans.VIEW_TYPE_WIDGET_DIGITALCLOCK -> new ItemDigitalClock(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_TABLAYOUT -> new ItemTabLayout(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_VIEWPAGER -> new ItemViewPager(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_VIEWPAGER2 -> new ItemViewPager2(context);
            case ViewBeans.VIEW_TYPE_WIDGET_MATERIALSWITCH -> new ItemMaterialSwitch(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_BOTTOMNAVIGATIONVIEW -> new ItemBottomNavigationView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_BADGEVIEW -> new ItemBadgeView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_PATTERNLOCKVIEW -> new ItemPatternLockView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_WAVESIDEBAR -> new ItemWaveSideBar(context);
            case ViewBeans.VIEW_TYPE_WIDGET_MATERIALBUTTON -> new ItemMaterialButton(context);
            case ViewBeans.VIEW_TYPE_WIDGET_SIGNINBUTTON -> new ItemSignInButton(context);
            case ViewBeans.VIEW_TYPE_WIDGET_CIRCLEIMAGEVIEW -> new ItemCircleImageView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_LOTTIEANIMATIONVIEW -> new ItemLottieAnimation(context);
            case ViewBeans.VIEW_TYPE_WIDGET_YOUTUBEPLAYERVIEW -> new ItemYoutubePlayer(context);
            case ViewBeans.VIEW_TYPE_WIDGET_OTPVIEW -> new ItemOTPView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_CODEVIEW -> new ItemCodeView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_RECYCLERVIEW -> new ItemRecyclerView(context);
            case DayDreamViewBeans.VIEW_TYPE_WIDGET_LOADINGINDICATOR -> new ItemLoadingIndicator(
                    SeekBarSliderHelper.createThemedContext(context, sc_id));
            case DayDreamViewBeans.VIEW_TYPE_WIDGET_MATERIALDIVIDER -> new ItemMaterialDivider(
                    SeekBarSliderHelper.createThemedContext(context, sc_id));
            case DayDreamViewBeans.VIEW_TYPE_WIDGET_BOTTOMSHEETDRAGHANDLEVIEW -> new ItemBottomSheetDragHandleView(
                    SeekBarSliderHelper.createThemedContext(context, sc_id));
            default -> getUnknownItemView(viewBean);
        };
        item.setId(++b);
        item.setTag(viewBean.id);
        ((ItemView) item).setBean(viewBean);
        updateItemView(item, viewBean);
        return item;
    }

    private boolean isBuiltInLinearLayout(String convert) {
        if (convert == null || convert.isEmpty()) return true;
        String name = convert.substring(convert.lastIndexOf('.') + 1);
        return name.equals("include")
                || name.equals("LinearLayout")
                || name.endsWith("LinearLayout")
                || name.endsWith("FrameLayout")
                || name.endsWith("ConstraintLayout");
    }

    private View getUnknownItemView(ViewBean bean) {
        return new ItemCustomView(context, null, bean, null, sc_id, false);
    }

    public void updateRootLayout(String sc_id, String fileName) {
        InjectRootLayoutManager manager = new InjectRootLayoutManager(sc_id);
        var currentBean = manager.toBean(fileName);
        View rootView = createItemView(currentBean);
        if (rootView instanceof ItemView sy) {
            sy.setFixed(true);
        }
        if (rootLayout != null) {
            removeView(rootLayout);
        }
        rootLayout = (ViewGroup) rootView;
        addView(rootLayout);
        invalidate();
    }

    public void setPreviewRoot(View rootView) {
        if (rootLayout != null) {
            removeView(rootLayout);
        }
        rootLayout = (ViewGroup) rootView;
        
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 
            ViewGroup.LayoutParams.MATCH_PARENT);
        rootLayout.setLayoutParams(lp);
        
        addView(rootLayout);
    }

    private void updateItemView(View view, ViewBean viewBean) {
        ImageBean imageBean;
        String str;
        var injectHandler = new InjectAttributeHandler(viewBean);
        if (viewBean.id.charAt(0) == '_') {
            LayoutParams layoutParams = new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            layoutParams.leftMargin = resolveDimenToPx(viewBean.layout.resMarginLeft, viewBean.layout.marginLeft);
            layoutParams.topMargin = resolveDimenToPx(viewBean.layout.resMarginTop, viewBean.layout.marginTop);
            layoutParams.rightMargin = resolveDimenToPx(viewBean.layout.resMarginRight, viewBean.layout.marginRight);
            layoutParams.bottomMargin = resolveDimenToPx(viewBean.layout.resMarginBottom, viewBean.layout.marginBottom);
            int layoutGravity = viewBean.layout.layoutGravity;
            if ((layoutGravity & Gravity.LEFT) == Gravity.LEFT) {
                layoutParams.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
            }
            if ((layoutGravity & Gravity.TOP) == Gravity.TOP) {
                layoutParams.addRule(RelativeLayout.ALIGN_PARENT_TOP);
            }
            if ((layoutGravity & Gravity.RIGHT) == Gravity.RIGHT) {
                layoutParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
            }
            if ((layoutGravity & Gravity.BOTTOM) == Gravity.BOTTOM) {
                layoutParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            }
            if ((layoutGravity & Gravity.CENTER_HORIZONTAL) == Gravity.CENTER_HORIZONTAL) {
                layoutParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
            }
            if ((layoutGravity & Gravity.CENTER_VERTICAL) == Gravity.CENTER_VERTICAL) {
                layoutParams.addRule(RelativeLayout.CENTER_VERTICAL);
            }
            if ((layoutGravity & Gravity.CENTER) == Gravity.CENTER) {
                layoutParams.addRule(RelativeLayout.CENTER_IN_PARENT);
            }
            view.setLayoutParams(layoutParams);
            if (viewBean.getClassInfo().b("FloatingActionButton") && (imageBean = viewBean.image) != null && (str = imageBean.resName) != null && !str.isEmpty()) {
                try {
                    FloatingActionButton fab = (FloatingActionButton) view;
                    if (resourcesManager != null && resourcesManager.h(viewBean.image.resName) == ProjectResourceBean.PROJECT_RES_TYPE_RESOURCE) {
                        int resourceId = getContext().getResources().getIdentifier(viewBean.image.resName, "drawable", getContext().getPackageName());
                        if (resourceId != 0) {
                            fab.setImageResource(resourceId);
                        }
                    } else if (viewBean.image.resName.equals("default_image")) {
                        fab.setImageResource(R.drawable.default_image);
                    } else {
                        Drawable d = DrawablePreviewRenderer.getDrawableFromProject(sc_id, viewBean.image.resName, 0, material3LibraryManager.canUseNightVariantColors());
                        if (d != null) fab.setImageDrawable(d);
                    }
                } catch (Exception exception) {}
            }
            float rotation = resolveDimenToFloat(viewBean.image.resRotate, (float) viewBean.image.rotate);
            view.setRotation(rotation);
            float alpha = resolveDimenToFloat(viewBean.resAlpha, viewBean.alpha);
            if (alpha == 1.0f) {
                view.setAlpha(viewBean.enabled != 0 ? 1.0f : 0.7f);
            } else {
                view.setAlpha(alpha);
            }
            view.setTranslationX(resolveDimenToPx(viewBean.resTranslationX, viewBean.translationX));
            view.setTranslationY(resolveDimenToPx(viewBean.resTranslationY, viewBean.translationY));
            view.setScaleX(resolveDimenToFloat(viewBean.resScaleX, viewBean.scaleX));
            view.setScaleY(resolveDimenToFloat(viewBean.resScaleY, viewBean.scaleY));
            view.setVisibility(View.VISIBLE);
            return;
        }
        
        updateLayout(view, viewBean);
        
        float rotation = resolveDimenToFloat(viewBean.image.resRotate, (float) viewBean.image.rotate);
        view.setRotation(rotation);
        float alpha = resolveDimenToFloat(viewBean.resAlpha, viewBean.alpha);
        if (alpha == 1.0f) {
            view.setAlpha(viewBean.enabled != 0 ? 1.0f : 0.7f);
        } else {
            view.setAlpha(alpha);
        }
        view.setTranslationX(resolveDimenToPx(viewBean.resTranslationX, viewBean.translationX));
        view.setTranslationY(resolveDimenToPx(viewBean.resTranslationY, viewBean.translationY));
        view.setScaleX(resolveDimenToFloat(viewBean.resScaleX, viewBean.scaleX));
        view.setScaleY(resolveDimenToFloat(viewBean.resScaleY, viewBean.scaleY));
        
        String backgroundResource = viewBean.layout.backgroundResource;
        boolean isCard = viewBean.type == ViewBeans.VIEW_TYPE_LAYOUT_CARDVIEW;

        // Apply the drawable background to every view type (Button, TextView, EditText, ...),
        // not only LinearLayout. CardView keeps its own background unless the flag is enabled.
        if (backgroundResource != null && !backgroundResource.isEmpty() && (!isCard || PREVIEW_CARD_ANDROID_BACKGROUND)) {
            try {
                int builtInDrawableId = getContext().getResources().getIdentifier(backgroundResource, "drawable", getContext().getPackageName());
                if (resourcesManager != null && resourcesManager.h(backgroundResource) == ProjectResourceBean.PROJECT_RES_TYPE_RESOURCE && builtInDrawableId != 0) {
                    view.setBackgroundResource(builtInDrawableId);
                } else {
                    Drawable customD = DrawablePreviewRenderer.getDrawableFromProject(sc_id, backgroundResource, 0, material3LibraryManager.canUseNightVariantColors());
                    if (customD != null) {
                        view.setBackground(customD);
                    } else if (resourcesManager != null) { 
                        String backgroundRes = resourcesManager.f(backgroundResource);
                        if (backgroundRes.endsWith(".9.png")) {
                            Bitmap decodedBitmap = zB.a(backgroundRes);
                            byte[] ninePatchChunk = decodedBitmap.getNinePatchChunk();
                            if (NinePatch.isNinePatchChunk(ninePatchChunk)) {
                                view.setBackground(new NinePatchDrawable(getResources(), decodedBitmap, ninePatchChunk, new Rect(), null));
                            } else {
                                view.setBackground(new BitmapDrawable(getResources(), backgroundRes));
                            }
                        } else {
                            Bitmap decodeFile2 = BitmapFactory.decodeFile(backgroundRes);
                            int round2 = Math.round(getResources().getDisplayMetrics().density / 2.0f);
                            view.setBackground(new BitmapDrawable(getResources(), Bitmap.createScaledBitmap(decodeFile2, decodeFile2.getWidth() * round2, decodeFile2.getHeight() * round2, true)));
                        }
                    }
                }
            } catch (Exception e) {
                Log.e("DEBUG", e.getMessage(), e);
            }
        }
        
        Gx classInfo = viewBean.getClassInfo();
        if (view instanceof ItemCustomView itemCustomView) {
            View realView = itemCustomView.getRealCustomView();
            if (realView != null) {
                if (realView instanceof EditText editText) {
                    if (viewBean.text != null && viewBean.text.text != null && !viewBean.text.text.isEmpty()) {
                        updateEditText(editText, viewBean);
                    }
                } else if (realView instanceof CompoundButton compoundButton) {
                    compoundButton.setChecked(viewBean.checked != 0);
                    if (viewBean.text != null && viewBean.text.text != null && !viewBean.text.text.isEmpty()) {
                        updateTextView(compoundButton, viewBean);
                    }
                } else if (realView instanceof TextView textView) {
                    if (viewBean.text != null && viewBean.text.text != null && !viewBean.text.text.isEmpty()) {
                        updateTextView(textView, viewBean);
                    }
                    if (viewBean.layout.gravity != LayoutBean.GRAVITY_NONE) {
                        textView.setGravity(viewBean.layout.gravity);
                    }
                } else if (realView instanceof ImageView imageView) {
                    if (viewBean.image != null && !viewBean.image.resName.isEmpty() && !viewBean.image.resName.equals("default_image")) {
                        try {
                            Drawable customD = DrawablePreviewRenderer.getDrawableFromProject(sc_id, viewBean.image.resName, 0, material3LibraryManager.canUseNightVariantColors());
                            if (customD != null) {
                                imageView.setImageDrawable(customD);
                            }
                        } catch (Exception ignored) {
                        }
                    }
                } else if (realView instanceof LinearLayout linearLayout) {
                    if (viewBean.layout.orientation != -1) {
                        linearLayout.setOrientation(viewBean.layout.orientation);
                    }
                }

                if (viewBean.layout.backgroundColor != 0) {
                    realView.setBackgroundColor(viewBean.layout.backgroundColor);
                }
                if (viewBean.layout.paddingLeft != 0 || viewBean.layout.paddingTop != 0 || viewBean.layout.paddingRight != 0 || viewBean.layout.paddingBottom != 0) {
                    realView.setPadding(viewBean.layout.paddingLeft, viewBean.layout.paddingTop, viewBean.layout.paddingRight, viewBean.layout.paddingBottom);
                }
            } else {
                itemCustomView.updateFallbackText(viewBean.convert);
            }

            if (viewBean.parentType == ViewBean.VIEW_TYPE_LAYOUT_RELATIVE) {
                updateRelative(view, injectHandler);
            }
            var elevation = injectHandler.getAttributeValueOf("elevation");
            if (!elevation.isEmpty()) {
                view.setElevation(resolveAttrSizePx(elevation, 0f));
            }
            applyVisibility(view, injectHandler);
            return;
        }

        if (classInfo.a("LinearLayout") && view instanceof LinearLayout) {
            LinearLayout linearLayout = (LinearLayout) view;
            linearLayout.setOrientation(viewBean.layout.orientation);
            linearLayout.setWeightSum(resolveDimenToFloat(viewBean.layout.resWeightSum, (float) viewBean.layout.weightSum));
            if (view instanceof ItemLinearLayout) {
                ((ItemLinearLayout) view).setLayoutGravity(viewBean.layout.gravity);
            }
        }
        if (viewBean.parentType == ViewBean.VIEW_TYPE_LAYOUT_RELATIVE) {
            updateRelative(view, injectHandler);
        }
        if (classInfo.a("TextView") && view instanceof TextView) {
            TextView textView = (TextView) view;
            updateTextView(textView, viewBean, injectHandler);
            if (!classInfo.b("Button") && !classInfo.b("Switch")) {
                textView.setGravity(viewBean.layout.gravity);
            } else {
                int gravity = viewBean.layout.gravity;
                if (gravity == LayoutBean.GRAVITY_NONE) {
                    textView.setGravity(Gravity.CENTER);
                } else {
                    textView.setGravity(gravity);
                }
            }
        }
        if (classInfo.a("EditText") && view instanceof EditText) {
            updateEditText((EditText) view, viewBean);
        }
        if (classInfo.a("ImageView") && view instanceof ImageView imageView) {
            String injectSrc = injectHandler.getAttributeValueOf("src");
            if (!injectSrc.isEmpty() && (PropertiesUtil.isHexColor(injectSrc) || injectSrc.startsWith("@color/") || injectSrc.startsWith("?") || injectSrc.startsWith("@android:color/"))) {
                imageView.setImageDrawable(new ColorDrawable(resolveAttrColor(injectSrc, Color.TRANSPARENT)));
            } else if (resourcesManager != null && resourcesManager.h(viewBean.image.resName) == ProjectResourceBean.PROJECT_RES_TYPE_RESOURCE) {
                imageView.setImageResource(getContext().getResources().getIdentifier(viewBean.image.resName, "drawable", getContext().getPackageName()));
            } else if (viewBean.image.resName.equals("default_image")) {
                imageView.setImageResource(R.drawable.default_image);
            } else {
                try {
                    Drawable customD = DrawablePreviewRenderer.getDrawableFromProject(sc_id, viewBean.image.resName, 0, material3LibraryManager.canUseNightVariantColors());
                    if (customD != null) {
                        imageView.setImageDrawable(customD);
                    } else if (resourcesManager != null) {
                        String imagelocation = resourcesManager.f(viewBean.image.resName);
                        File file = new File(imagelocation);
                        if (file.exists() && file.length() > 0) {
                            int round3 = Math.round(getResources().getDisplayMetrics().density / 2.0f);
                            if (imagelocation.endsWith(".xml")) {
                                FilePathUtil fpu = new FilePathUtil();
                                svgUtils.loadScaledSvgIntoImageView(imageView, fpu.getSvgFullPath(sc_id, viewBean.image.resName), round3);
                            } else {
                                Bitmap decodeFile3 = BitmapFactory.decodeFile(imagelocation);
                                imageView.setImageBitmap(Bitmap.createScaledBitmap(decodeFile3, decodeFile3.getWidth() * round3, decodeFile3.getHeight() * round3, true));
                            }
                        } else {
                            VectorDrawableLoader vectorDrawableLoader = new VectorDrawableLoader();
                            vectorDrawableLoader.setImageVectorFromFile(imageView, vectorDrawableLoader.getVectorFullPath(DesignActivity.sc_id, viewBean.image.resName));
                        }
                    }
                } catch (Exception unused2) {
                    viewBean.image.resName = "default_image";
                    imageView.setImageResource(R.drawable.default_image);
                }
            }
            String imageTint = injectHandler.getAttributeValueOf("tint");
            if (!imageTint.isEmpty()) {
                ImageViewCompat.setImageTintList(imageView, ColorStateList.valueOf(resolveAttrColor(imageTint, Color.TRANSPARENT)));
            } else {
                ImageViewCompat.setImageTintList(imageView, null);
            }
            if (classInfo.b("CircleImageView")) {
                updateCircleImageView((ItemCircleImageView) view, injectHandler);
            } else {
                imageView.setScaleType(ImageView.ScaleType.valueOf(viewBean.image.scaleType));
            }
        }
        if (classInfo.a("CompoundButton") && view instanceof CompoundButton) {
            ((CompoundButton) view).setChecked(viewBean.checked != 0);
        }
        if (view instanceof ItemMaterialSlider slider) {
            updateMaterialSlider(slider, viewBean, injectHandler);
        } else if (classInfo.b("SeekBar") && view instanceof SeekBar) {
            SeekBar seekBar = (SeekBar) view;
            seekBar.setProgress(viewBean.progress);
            seekBar.setMax(viewBean.max);
        }
        if (view instanceof ItemLoadingIndicator loadingIndicator) {
            updateLoadingIndicator(loadingIndicator, injectHandler);
        } else if (view instanceof ItemMaterialProgressIndicator indicator) {
            updateMaterialProgressIndicator(indicator, viewBean, injectHandler);
        } else if (classInfo.b("ProgressBar") && view instanceof ItemProgressBar) {
            ((ItemProgressBar) view).setProgressBarStyle(viewBean.progressStyle);
        }
        if (view instanceof ItemMaterialSwitch materialSwitch) {
            updateMaterialSwitch(materialSwitch, viewBean, injectHandler);
        }
        if (view instanceof ItemMaterialDivider divider) {
            updateMaterialDivider(divider, injectHandler);
        }
        if (view instanceof ItemBottomSheetDragHandleView dragHandle) {
            updateBottomSheetDragHandle(dragHandle, injectHandler);
        }
        if (classInfo.b("CalendarView") && view instanceof CalendarView) {
            ((CalendarView) view).setFirstDayOfWeek(viewBean.firstDayOfWeek);
        }
        if (classInfo.b("AdView") && view instanceof ItemAdView) {
            ((ItemAdView) view).setAdSize(viewBean.adSize);
        }
        if (classInfo.b("CardView") && view instanceof ItemCardView) {
            var cardView = (ItemCardView) view;
            cardView.setContentPadding(
                    viewBean.layout.paddingLeft,
                    viewBean.layout.paddingTop,
                    viewBean.layout.paddingRight,
                    viewBean.layout.paddingBottom);
            updateCardView(cardView, injectHandler);
        }
        if (classInfo.b("TabLayout") && view instanceof ItemTabLayout) {
            updateTabLayout((ItemTabLayout) view, injectHandler);
        }
        if ((classInfo.b("MaterialButton") || view instanceof ItemMaterialButton) && view instanceof ItemMaterialButton) {
            updateMaterialButton((ItemMaterialButton) view, viewBean, injectHandler);
        }
        if (classInfo.b("SignInButton") && view instanceof ItemSignInButton) {
            ItemSignInButton button = (ItemSignInButton) view;
            boolean hasButtonSize = false;
            boolean hasColorScheme = false;
            for (String line : viewBean.inject.split("\n")) {
                if (line.contains("buttonSize")) {
                    String buttonSize = extractAttrValue(line, "app:buttonSize");
                    if (!buttonSize.startsWith("@")) {
                        hasButtonSize = true;
                        switch (buttonSize) {
                            case "icon_only":
                                button.setSize(ItemSignInButton.ButtonSize.ICON_ONLY);
                                break;
                            case "wide":
                                button.setSize(ItemSignInButton.ButtonSize.WIDE);
                                break;
                            case "standard":
                            default:
                                button.setSize(ItemSignInButton.ButtonSize.STANDARD);
                                break;
                        }
                    }
                }
                if (line.contains("colorScheme")) {
                    String colorScheme = extractAttrValue(line, "app:colorScheme");
                    if (!colorScheme.startsWith("@")) {
                        hasColorScheme = true;
                        switch (colorScheme) {
                            case "dark":
                                button.setColorScheme(ItemSignInButton.ColorScheme.DARK);
                                break;
                            case "auto":
                            case "light":
                            default:
                                button.setColorScheme(ItemSignInButton.ColorScheme.LIGHT);
                                break;
                        }
                    }
                }
                if (!hasButtonSize) button.setSize(ItemSignInButton.ButtonSize.STANDARD);
                if (!hasColorScheme) button.setColorScheme(ItemSignInButton.ColorScheme.LIGHT);
            }
        }
        var elevation = injectHandler.getAttributeValueOf("elevation");
        if (!elevation.isEmpty()) {
            view.setElevation(resolveAttrSizePx(elevation, 0f));
        }
        applyVisibility(view, injectHandler);
        if (view instanceof EditorListItem listItem) {
            String listitem = injectHandler.getAttributeValueOf("listitem");
            String itemCount = injectHandler.getAttributeValueOf("itemCount");
            if (!TextUtils.isEmpty(listitem)) {
                listItem.setListItem(android.R.layout.simple_list_item_1);
            }
            if (!TextUtils.isEmpty(itemCount)) {
                if (TextUtils.isEmpty(listitem)) {
                    try {
                        listItem.setItemCount(Integer.parseInt(itemCount));
                    } catch (Exception exception) {}
                }
            }
        }
    }

    public ItemView findItemViewByTag(String str) {
        View findViewWithTag = null;
        if (str.charAt(0) == '_') {
            findViewWithTag = findViewWithTag(str);
        } else {
            if (rootLayout != null) {
                findViewWithTag = rootLayout.findViewWithTag(str);
            }
        }
        if (findViewWithTag instanceof ItemView) {
            return (ItemView) findViewWithTag;
        }
        return null;
    }

    public void updateViewBeanProperties(ViewBean viewBean, int i, int i2) {
        if (viewInfo != null) {
            View view = viewInfo.view();
            if (view instanceof LinearLayout) {
                viewBean.preIndex = viewBean.index;
                viewBean.index = viewInfo.index();
                viewBean.preParent = viewBean.parent;
                viewBean.parent = view.getTag().toString();
                viewBean.preParentType = viewBean.parentType;
                viewBean.parentType = ViewBean.VIEW_TYPE_LAYOUT_LINEAR;
            } else if (view instanceof ItemVerticalScrollView) {
                viewBean.preIndex = viewBean.index;
                viewBean.index = viewInfo.index();
                viewBean.preParent = viewBean.parent;
                viewBean.parent = view.getTag().toString();
                viewBean.preParentType = viewBean.parentType;
                viewBean.parentType = ViewBean.VIEW_TYPE_LAYOUT_VSCROLLVIEW;
                viewBean.layout.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            } else if (view instanceof ItemHorizontalScrollView) {
                viewBean.preIndex = viewBean.index;
                viewBean.index = viewInfo.index();
                viewBean.preParent = viewBean.parent;
                viewBean.parent = view.getTag().toString();
                viewBean.preParentType = viewBean.parentType;
                viewBean.parentType = ViewBean.VIEW_TYPE_LAYOUT_HSCROLLVIEW;
                viewBean.layout.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            } else if (view instanceof ItemCardView) {
                viewBean.preIndex = viewBean.index;
                viewBean.index = viewInfo.index();
                viewBean.preParent = viewBean.parent;
                viewBean.parent = view.getTag().toString();
                viewBean.preParentType = viewBean.parentType;
                viewBean.parentType = ViewBeans.VIEW_TYPE_LAYOUT_CARDVIEW;
                viewBean.layout.width = ViewGroup.LayoutParams.MATCH_PARENT;
            } else if (view instanceof ItemRelativeLayout) {
                viewBean.preIndex = viewBean.index;
                viewBean.index = viewInfo.index();
                viewBean.preParent = viewBean.parent;
                viewBean.parent = view.getTag().toString();
                viewBean.preParentType = viewBean.parentType;
                viewBean.parentType = ViewBean.VIEW_TYPE_LAYOUT_RELATIVE;
            }
        } else {
            viewBean.preIndex = viewBean.index;
            viewBean.preParent = viewBean.parent;
            viewBean.parent = "root";
            viewBean.preParentType = viewBean.parentType;
            if (rootLayout instanceof ItemView sy) {
                viewBean.parentType = sy.getBean().type;
            } else {
                viewBean.parentType = ViewBean.VIEW_TYPE_LAYOUT_LINEAR;
            }
            viewBean.index = -1;
        }
    }

    public View addFab(ViewBean viewBean) {
        View findViewWithTag = findViewWithTag("_fab");
        if (findViewWithTag != null) {
            return findViewWithTag;
        }
        ItemFloatingActionButton itemFloatingActionButton = new ItemFloatingActionButton(context);
        itemFloatingActionButton.setTag("_fab");
        itemFloatingActionButton.setLayoutParams(new LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        itemFloatingActionButton.setMainColor(ProjectFile.getColor(sc_id, ProjectFile.COLOR_ACCENT));
        itemFloatingActionButton.setFixed(true);
        if (viewBean == null) {
            ViewBean viewBean2 = new ViewBean("_fab", ViewBean.VIEW_TYPE_WIDGET_FAB);
            LayoutBean layoutBean = viewBean2.layout;
            layoutBean.marginLeft = 16;
            layoutBean.marginTop = 16;
            layoutBean.marginRight = 16;
            layoutBean.marginBottom = 16;
            layoutBean.layoutGravity = Gravity.RIGHT | Gravity.BOTTOM;
            itemFloatingActionButton.setBean(viewBean2);
        } else {
            itemFloatingActionButton.setBean(viewBean);
        }
        addView(itemFloatingActionButton);
        updateItemView(itemFloatingActionButton, itemFloatingActionButton.getBean());
        return itemFloatingActionButton;
    }

    public void resetView(boolean shouldClearViewInfo) {
        highlightedTextView.setVisibility(View.GONE);
        ViewParent parent = highlightedTextView.getParent();
        if (parent != null) {
            ((ViewGroup) parent).removeView(highlightedTextView);
        }
        if (shouldClearViewInfo) {
            viewInfo = null;
        }
    }

    public void updateView(int x, int y, int width, int height) {
        ViewInfo viewInfo = getViewInfo(x, y);
        if (viewInfo == null) {
            resetView(true);
        } else if (this.viewInfo != viewInfo) {
            resetView(true);
            ViewGroup viewGroup = (ViewGroup) viewInfo.view();
            viewGroup.addView(highlightedTextView, viewInfo.index());
            if (viewGroup instanceof LinearLayout) {
                highlightedTextView.setLayoutParams(new LinearLayout.LayoutParams(width, height));
            } else if (viewGroup instanceof FrameLayout) {
                highlightedTextView.setLayoutParams(new FrameLayout.LayoutParams(width, height));
            } else {
                highlightedTextView.setLayoutParams(new LayoutParams(width, height));
            }
            highlightedTextView.setVisibility(View.VISIBLE);
            this.viewInfo = viewInfo;
        }
    }

    private ViewInfo getViewInfo(int x, int y) {
        ViewInfo result = null;
        int highestPriority = -1;
        for (ViewInfo viewInfo : viewInfos) {
            if (viewInfo.rect().contains(x, y) && highestPriority < viewInfo.depth()) {
                highestPriority = viewInfo.depth();
                result = viewInfo;
            }
        }
        return result;
    }

    private void a(ViewBean view, ItemLinearLayout linearLayout) {
        float scaleX = getScaleX();
        float scaleY = getScaleY();
        int[] locationOnScreen = new int[2];
        linearLayout.getLocationOnScreen(locationOnScreen);
        int layoutGravity = linearLayout.getLayoutGravity();
        int horizontalGravity = layoutGravity & Gravity.FILL_HORIZONTAL;
        int verticalGravity = layoutGravity & Gravity.FILL_VERTICAL;
        Rect parentRect = new Rect(locationOnScreen[0], locationOnScreen[1], (int) (linearLayout.getWidth() * getScaleX()) + locationOnScreen[0], (int) (linearLayout.getHeight() * getScaleY()) + locationOnScreen[1]);
        addViewInfo(parentRect, linearLayout, -1, calculateViewDepth(linearLayout));

        int parentWidth = (int) (linearLayout.getMeasuredWidth() * scaleX);
        int parentHeight = (int) (linearLayout.getMeasuredHeight() * scaleY);
        int paddingLeft = parentRect.left + (int) (linearLayout.getPaddingLeft() * scaleX);
        int paddingTop = parentRect.top + (int) (linearLayout.getPaddingTop() * scaleY);

        int childIndex = 0;
        for (int i = 0; i < linearLayout.getChildCount(); i++) {
            View child = linearLayout.getChildAt(i);
            if (child != null && child.getTag() != null && (view == null || view.id == null || !child.getTag().equals(view.id)) && child.getVisibility() == View.VISIBLE) {
                int[] childLocationOnScreen = new int[2];
                linearLayout.getLocationOnScreen(childLocationOnScreen);
                Rect childRect = new Rect();
                var layoutParams = (LinearLayout.LayoutParams) child.getLayoutParams();
                int leftMargin = layoutParams.leftMargin;
                int rightMargin = layoutParams.rightMargin;
                int topMargin = layoutParams.topMargin;
                int bottomMargin = layoutParams.bottomMargin;
                int childWidth = (int) (child.getMeasuredWidth() * linearLayout.getScaleX());
                int childHeight = (int) (child.getMeasuredHeight() * linearLayout.getScaleY());
                if (linearLayout.getOrientation() == LinearLayout.VERTICAL) {
                    if (verticalGravity == Gravity.CENTER_VERTICAL) {
                        int childTopY;
                        if (i == 0) {
                            childTopY = childLocationOnScreen[1] - (int) (topMargin * scaleY);
                            int parentLeft = parentRect.left;
                            addViewInfo(
                                    new Rect(
                                            parentLeft,
                                            paddingTop,
                                            parentWidth + parentLeft,
                                            childTopY),
                                    linearLayout,
                                    0,
                                    calculateViewDepth(linearLayout) + 1);
                        } else {
                            childTopY = paddingTop;
                        }
                        paddingTop =
                                (int) ((topMargin + childHeight + bottomMargin) * scaleY)
                                        + childTopY;
                        int parentLeft = parentRect.left;
                        childRect.left = paddingLeft;
                        childRect.top = childTopY;
                        childRect.right = parentWidth + parentLeft;
                        childRect.bottom = paddingTop;
                        paddingLeft = parentLeft;
                    } else if (verticalGravity == Gravity.BOTTOM) {
                        int childTopY = (int) (topMargin * scaleY);
                        paddingLeft = parentRect.left;
                        childRect.left = paddingLeft;
                        childRect.top = paddingTop;
                        childRect.right = parentWidth + paddingLeft;
                        childRect.bottom = paddingTop - childTopY;
                        paddingTop = (int) ((paddingTop + childHeight + bottomMargin) * scaleY);
                    } else {
                        int childBottomY =
                                (int) ((childHeight + topMargin + bottomMargin) * scaleY)
                                        + paddingTop;
                        paddingLeft = parentRect.left;
                        childRect.left = paddingLeft;
                        childRect.top = paddingTop;
                        childRect.right = parentWidth + paddingLeft;
                        childRect.bottom = childBottomY;
                        paddingTop = childBottomY;
                    }
                } else {
                    if (horizontalGravity == Gravity.CENTER_HORIZONTAL) {
                        if (i == 0) {
                            int childStartX = childLocationOnScreen[0] - (int) (leftMargin * scaleX);
                            int parentTop = parentRect.top;
                            addViewInfo(
                                    new Rect(
                                            paddingLeft,
                                            parentTop,
                                            childStartX,
                                            parentHeight + parentTop),
                                    linearLayout,
                                    0,
                                    calculateViewDepth(linearLayout) + 1);
                            paddingLeft = childStartX;
                        }
                        paddingTop = parentRect.top;
                        childRect.left = paddingLeft;
                        childRect.top = paddingTop;
                        childRect.right =
                                (int) ((childWidth + leftMargin + rightMargin) * scaleX)
                                        + paddingLeft;
                        childRect.bottom = parentHeight + paddingTop;
                        paddingLeft = childRect.right;
                    } else if (horizontalGravity == Gravity.RIGHT) {
                        paddingTop = parentRect.top;
                        childRect.left = paddingLeft;
                        childRect.top = paddingTop;
                        childRect.right = paddingLeft - (int) (leftMargin * scaleX);
                        childRect.bottom = parentHeight + paddingTop;
                        paddingLeft = (int) ((paddingLeft + childWidth + rightMargin) * scaleX);
                    } else {
                        paddingTop = parentRect.top;
                        childRect.left = paddingLeft;
                        childRect.top = paddingTop;
                        childRect.right =
                                (int) ((childWidth + leftMargin + rightMargin) * scaleX)
                                        + paddingLeft;
                        childRect.bottom = parentHeight + paddingTop;
                        paddingLeft = childRect.right;
                    }
                }
                addViewInfo(
                        childRect, linearLayout, childIndex, calculateViewDepth(linearLayout) + 1);

                if (child instanceof ItemLinearLayout) {
                    a(view, (ItemLinearLayout) child);
                } else if (child instanceof ItemHorizontalScrollView) {
                    a(view, (ViewGroup) child);
                } else if (child instanceof ItemVerticalScrollView) {
                    a(view, (ViewGroup) child);
                } else if (child instanceof ItemCardView) {
                    a(view, (ViewGroup) child);
                } else if (child instanceof ItemRelativeLayout relativeLayout) {
                    addDroppableForViewGroup(view, relativeLayout);
                }
                childIndex++;
            }


        }
    }

    private void addDroppableForViewGroup(ViewBean viewBean, ViewGroup viewGroup) {
        int[] viewLocationOnScreen = new int[2];
        viewGroup.getLocationOnScreen(viewLocationOnScreen);
        int xCoordinate = viewLocationOnScreen[0];
        int yCoordinate = viewLocationOnScreen[1];
        addViewInfo(new Rect(xCoordinate, yCoordinate,
                        (int) (viewGroup.getWidth() * getScaleX()) + xCoordinate,
                        (int) (viewGroup.getHeight() * getScaleY()) + yCoordinate),
                viewGroup, -1, calculateViewDepth(viewGroup)
        );
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View childAt = viewGroup.getChildAt(i);
            if (childAt != null && childAt.getTag() != null && (viewBean == null || viewBean.id == null || !childAt.getTag().equals(viewBean.id)) && childAt.getVisibility() == View.VISIBLE) {
                if (childAt instanceof ItemLinearLayout) {
                    a(viewBean, (ItemLinearLayout) childAt);
                } else if (childAt instanceof ItemHorizontalScrollView) {
                    a(viewBean, (ViewGroup) childAt);
                } else if (childAt instanceof ItemVerticalScrollView) {
                    a(viewBean, (ViewGroup) childAt);
                } else if (childAt instanceof ItemCardView) {
                    a(viewBean, (ViewGroup) childAt);
                } else if (childAt instanceof ItemRelativeLayout relativeLayout) {
                    addDroppableForViewGroup(viewBean, relativeLayout);
                }
            }
        }
    }

    private void a(ViewBean viewBean, ViewGroup viewGroup) {
        int childCount = viewGroup.getChildCount();
        int index = 0;
        for (int i = 0; i < childCount; i++) {
            View childAt = viewGroup.getChildAt(i);
            if (childAt != null && childAt.getTag() != null && (viewBean == null || viewBean.id == null || !childAt.getTag().equals(viewBean.id)) && childAt.getVisibility() == View.VISIBLE) {
                index++;
                if (childAt instanceof ItemLinearLayout) {
                    a(viewBean, (ItemLinearLayout) childAt);
                } else if (childAt instanceof ItemHorizontalScrollView) {
                    a(viewBean, (ViewGroup) childAt);
                } else if (childAt instanceof ItemVerticalScrollView) {
                    a(viewBean, (ViewGroup) childAt);
                } else if (childAt instanceof ItemCardView) {
                    a(viewBean, (ViewGroup) childAt);
                } else if (childAt instanceof ItemRelativeLayout relativeLayout) {
                    addDroppableForViewGroup(viewBean, relativeLayout);
                }
            }
        }
        if (index < 1) {
            int[] viewLocationOnScreen = new int[2];
            viewGroup.getLocationOnScreen(viewLocationOnScreen);
            int xCoordinate = viewLocationOnScreen[0];
            int yCoordinate = viewLocationOnScreen[1];
            addViewInfo(new Rect(xCoordinate, yCoordinate,
                            (int) (viewGroup.getWidth() * getScaleX()) + xCoordinate,
                            (int) (viewGroup.getHeight() * getScaleY()) + yCoordinate),
                    viewGroup, -1, calculateViewDepth(viewGroup)
            );
        }
    }

    private void addViewInfo(Rect rect, View view, int i, int i2) {
        viewInfos.add(new ViewInfo(rect, view, i, i2));
    }

    public void addViewAndUpdateIndex(View view) {
        ViewBean bean = ((ItemView) view).getBean();
        if (rootLayout != null) {
            ViewGroup viewGroup = rootLayout.findViewWithTag(bean.parent);
            if (viewGroup != null) {
                viewGroup.addView(view, Math.min(Math.max(bean.index, -1), viewGroup.getChildCount()));
                if (bean.parentType == ViewBean.VIEW_TYPE_LAYOUT_RELATIVE) {
                    updateRelativeParentViews(view, new InjectAttributeHandler(bean));
                }
                if (viewGroup instanceof ScrollContainer scrollContainer) {
                    scrollContainer.reindexChildren();
                }
            }
        }
        invalidate();
    }

    private int getActualParentType(View view, int defaultValue) {
        var parent = (ViewGroup) view.getParent();
        if (parent != null) {
            if (parent instanceof ItemLinearLayout) {
                return ViewBean.VIEW_TYPE_LAYOUT_LINEAR;
            } else if (parent instanceof ItemRelativeLayout) {
                return ViewBean.VIEW_TYPE_LAYOUT_RELATIVE;
            } else if (parent instanceof ItemCardView) {
                return ViewBeans.VIEW_TYPE_LAYOUT_CARDVIEW;
            } else if (parent instanceof ItemHorizontalScrollView) {
                return ViewBean.VIEW_TYPE_LAYOUT_HSCROLLVIEW;
            } else if (parent instanceof ItemVerticalScrollView) {
                return ViewBean.VIEW_TYPE_LAYOUT_VSCROLLVIEW;
            }
        }
        return defaultValue;
    }

    public float resolveDimenToFloat(String resDimen, float defaultVal) {
        if (resDimen != null && !resDimen.isEmpty()) {
            String dimenVal = getXmlDimen(resDimen);
            if (dimenVal != null) {
                try {
                    String numStr = dimenVal.trim().replaceAll("[^0-9.-]", "");
                    if (!numStr.isEmpty()) {
                        return Float.parseFloat(numStr);
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return defaultVal;
    }

    public int resolveDimenToDp(String resDimen, int defaultDpValue) {
        if (resDimen != null && !resDimen.isEmpty()) {
            String dimenVal = getXmlDimen(resDimen);
            if (dimenVal != null) {
                String trimmed = dimenVal.trim().toLowerCase();
                try {
                    String numStr = trimmed.replaceAll("[^0-9.-]", "");
                    if (!numStr.isEmpty()) {
                        return (int) Float.parseFloat(numStr);
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return defaultDpValue;
    }

    public float resolveDimenToPx(String resDimen, float defaultDpValue) {
        if (resDimen != null && !resDimen.isEmpty()) {
            String dimenVal = getXmlDimen(resDimen);
            if (dimenVal != null) {
                try {
                    String numStr = dimenVal.trim().replaceAll("[^0-9.-]", "");
                    if (!numStr.isEmpty()) {
                        float dp = Float.parseFloat(numStr);
                        return wB.a(getContext(), dp);
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return wB.a(getContext(), defaultDpValue);
    }

    public int resolveDimenToPx(String resDimen, int defaultDpValue) {
        if (resDimen != null && !resDimen.isEmpty()) {
            String dimenVal = getXmlDimen(resDimen);
            if (dimenVal != null) {
                String trimmed = dimenVal.trim().toLowerCase();
                if (trimmed.equals("match_parent") || trimmed.equals("-1")) {
                    return ViewGroup.LayoutParams.MATCH_PARENT;
                }
                if (trimmed.equals("wrap_content") || trimmed.equals("-2")) {
                    return ViewGroup.LayoutParams.WRAP_CONTENT;
                }
                try {
                    String numStr = trimmed.replaceAll("[^0-9.-]", "");
                    if (!numStr.isEmpty()) {
                        float dp = Float.parseFloat(numStr);
                        return (int) wB.a(getContext(), dp);
                    }
                } catch (Exception ignored) {
                }
            }
        }
        if (defaultDpValue > 0) {
            return (int) wB.a(getContext(), (float) defaultDpValue);
        }
        return defaultDpValue;
    }

    private void updateLayout(View view, ViewBean viewBean) {
        LayoutBean layoutBean = viewBean.layout;
        int width = resolveDimenToPx(layoutBean.resWidth, layoutBean.width);
        int height = resolveDimenToPx(layoutBean.resHeight, layoutBean.height);

        int leftMargin = resolveDimenToPx(layoutBean.resMarginLeft, layoutBean.marginLeft);
        int topMargin = resolveDimenToPx(layoutBean.resMarginTop, layoutBean.marginTop);
        int rightMargin = resolveDimenToPx(layoutBean.resMarginRight, layoutBean.marginRight);
        int bottomMargin = resolveDimenToPx(layoutBean.resMarginBottom, layoutBean.marginBottom);

        int paddingLeft = resolveDimenToDp(layoutBean.resPaddingLeft, layoutBean.paddingLeft);
        int paddingTop = resolveDimenToDp(layoutBean.resPaddingTop, layoutBean.paddingTop);
        int paddingRight = resolveDimenToDp(layoutBean.resPaddingRight, layoutBean.paddingRight);
        int paddingBottom = resolveDimenToDp(layoutBean.resPaddingBottom, layoutBean.paddingBottom);

        if (viewBean.layout.backgroundResColor == null) {
            view.setBackgroundColor(viewBean.layout.backgroundColor);
        } else {
            view.setBackgroundColor(PropertiesUtil.parseColor(colorsEditorManager.getColorValue(context, viewBean.layout.backgroundResColor, 3, material3LibraryManager.canUseNightVariantColors())));
        }
        if (viewBean.parentType == ViewBean.VIEW_TYPE_LAYOUT_LINEAR) {
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(width, height);
            layoutParams2.setMargins(leftMargin, topMargin, rightMargin, bottomMargin);
            view.setPadding(paddingLeft, paddingTop, paddingRight, paddingBottom);
            int layoutGravity = viewBean.layout.layoutGravity;
            if (layoutGravity != LayoutBean.GRAVITY_NONE) {
                layoutParams2.gravity = layoutGravity;
            }
            layoutParams2.weight = resolveDimenToDp(layoutBean.resWeight, layoutBean.weight);
            view.setLayoutParams(layoutParams2);
        } else if (viewBean.parentType == ViewBean.VIEW_TYPE_LAYOUT_RELATIVE) {
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(width, height);
            layoutParams2.setMargins(leftMargin, topMargin, rightMargin, bottomMargin);
            view.setPadding(paddingLeft, paddingTop, paddingRight, paddingBottom);
            view.setLayoutParams(layoutParams2);
        } else {
            FrameLayout.LayoutParams layoutParams3 = new FrameLayout.LayoutParams(width, height);
            layoutParams3.setMargins(leftMargin, topMargin, rightMargin, bottomMargin);
            view.setPadding(paddingLeft, paddingTop, paddingRight, paddingBottom);
            int layoutGravity = viewBean.layout.layoutGravity;
            if (layoutGravity != LayoutBean.GRAVITY_NONE) {
                layoutParams3.gravity = layoutGravity;
            }
            view.setLayoutParams(layoutParams3);
        }
    }

    private void updateRelativeParentViews(View view, InjectAttributeHandler handler) {
        var viewBean = handler.getBean();
        updateRelative(view, handler);

        ViewGroup parent = rootLayout.findViewWithTag(viewBean.parent);
        if (parent == null) {
            return;
        }

        for (int i = 0; i < parent.getChildCount(); i++) {
            var child = parent.getChildAt(i);
            if (child instanceof ItemView editorItem) {
                updateRelative(child, new InjectAttributeHandler(editorItem.getBean()));
            }
        }
    }

    private void updateRelative(View view, InjectAttributeHandler handler) {
        String layout_centerInParent = handler.getAttributeValueOf("layout_centerInParent");
        String layout_centerVertical = handler.getAttributeValueOf("layout_centerVertical");
        String layout_centerHorizontal = handler.getAttributeValueOf("layout_centerHorizontal");

        var bean = handler.getBean();
        var parent = bean.parentAttributes;
        if (Boolean.parseBoolean(layout_centerInParent)
                || parent.containsKey("android:layout_centerInParent")
                && Boolean.parseBoolean(parent.get("android:layout_centerInParent")))
            InvokeUtil.invoke(
                    view.getLayoutParams(),
                    "addRule",
                    new Class[]{int.class},
                    RelativeLayout.CENTER_IN_PARENT);

        if (Boolean.parseBoolean(layout_centerVertical)
                || parent.containsKey("android:layout_centerVertical")
                && Boolean.parseBoolean(parent.get("android:layout_centerVertical")))
            InvokeUtil.invoke(
                    view.getLayoutParams(),
                    "addRule",
                    new Class[]{int.class},
                    RelativeLayout.CENTER_VERTICAL);

        if (Boolean.parseBoolean(layout_centerHorizontal)
                || parent.containsKey("android:layout_centerHorizontal")
                && Boolean.parseBoolean(parent.get("android:layout_centerHorizontal")))
            InvokeUtil.invoke(
                    view.getLayoutParams(),
                    "addRule",
                    new Class[]{int.class},
                    RelativeLayout.CENTER_HORIZONTAL);

        String layout_alignParentStart = handler.getAttributeValueOf("layout_alignParentStart");
        String layout_alignParentRight = handler.getAttributeValueOf("layout_alignParentRight");
        String layout_alignParentTop = handler.getAttributeValueOf("layout_alignParentTop");
        String layout_alignParentEnd = handler.getAttributeValueOf("layout_alignParentEnd");
        String layout_alignParentLeft = handler.getAttributeValueOf("layout_alignParentLeft");
        String layout_alignParentBottom = handler.getAttributeValueOf("layout_alignParentBottom");

        if (Boolean.parseBoolean(layout_alignParentStart)
                || parent.containsKey("android:layout_alignParentStart")
                && Boolean.parseBoolean(parent.get("android:layout_alignParentStart"))) {
            InvokeUtil.invoke(
                    view.getLayoutParams(),
                    "addRule",
                    new Class[]{int.class},
                    RelativeLayout.ALIGN_PARENT_START);
        }

        if (Boolean.parseBoolean(layout_alignParentRight)
                || parent.containsKey("android:layout_alignParentRight")
                && Boolean.parseBoolean(parent.get("android:layout_alignParentRight"))) {
            InvokeUtil.invoke(
                    view.getLayoutParams(),
                    "addRule",
                    new Class[]{int.class},
                    RelativeLayout.ALIGN_PARENT_RIGHT);
        }

        if (Boolean.parseBoolean(layout_alignParentTop)
                || parent.containsKey("android:layout_alignParentTop")
                && Boolean.parseBoolean(parent.get("android:layout_alignParentTop"))) {
            InvokeUtil.invoke(
                    view.getLayoutParams(),
                    "addRule",
                    new Class[]{int.class},
                    RelativeLayout.ALIGN_PARENT_TOP);
        }

        if (Boolean.parseBoolean(layout_alignParentEnd)
                || parent.containsKey("android:layout_alignParentEnd")
                && Boolean.parseBoolean(parent.get("android:layout_alignParentEnd"))) {
            InvokeUtil.invoke(
                    view.getLayoutParams(),
                    "addRule",
                    new Class[]{int.class},
                    RelativeLayout.ALIGN_PARENT_END);
        }

        if (Boolean.parseBoolean(layout_alignParentLeft)
                || parent.containsKey("android:layout_alignParentLeft")
                && Boolean.parseBoolean(parent.get("android:layout_alignParentLeft"))) {
            InvokeUtil.invoke(
                    view.getLayoutParams(),
                    "addRule",
                    new Class[]{int.class},
                    RelativeLayout.ALIGN_PARENT_LEFT);
        }

        if (Boolean.parseBoolean(layout_alignParentBottom)
                || parent.containsKey("android:layout_alignParentBottom")
                && Boolean.parseBoolean(parent.get("android:layout_alignParentBottom"))) {
            InvokeUtil.invoke(
                    view.getLayoutParams(),
                    "addRule",
                    new Class[]{int.class},
                    RelativeLayout.ALIGN_PARENT_BOTTOM);
        }

        if (parent.containsKey("android:layout_alignStart")) {
            setRelativeRule(view, parent.get("android:layout_alignStart"), RelativeLayout.ALIGN_START);
        } else setRelativeRule(view, handler, "layout_alignStart", RelativeLayout.ALIGN_START);
        if (parent.containsKey("android:layout_alignRight")) {
            setRelativeRule(view, parent.get("android:layout_alignRight"), RelativeLayout.ALIGN_RIGHT);
        } else setRelativeRule(view, handler, "layout_alignRight", RelativeLayout.ALIGN_RIGHT);
        if (parent.containsKey("android:layout_alignTop")) {
            setRelativeRule(view, parent.get("android:layout_alignTop"), RelativeLayout.ALIGN_TOP);
        } else setRelativeRule(view, handler, "layout_alignTop", RelativeLayout.ALIGN_TOP);
        if (parent.containsKey("android:layout_alignEnd")) {
            setRelativeRule(view, parent.get("android:layout_alignEnd"), RelativeLayout.ALIGN_END);
        } else setRelativeRule(view, handler, "layout_alignEnd", RelativeLayout.ALIGN_END);
        if (parent.containsKey("android:layout_alignLeft")) {
            setRelativeRule(view, parent.get("android:layout_alignLeft"), RelativeLayout.ALIGN_LEFT);
        } else setRelativeRule(view, handler, "layout_alignLeft", RelativeLayout.ALIGN_LEFT);
        if (parent.containsKey("android:layout_alignBottom")) {
            setRelativeRule(view, parent.get("android:layout_alignBottom"), RelativeLayout.ALIGN_BOTTOM);
        } else setRelativeRule(view, handler, "layout_alignBottom", RelativeLayout.ALIGN_BOTTOM);
        if (parent.containsKey("android:layout_alignBaseline")) {
            setRelativeRule(view, parent.get("android:layout_alignBaseline"), RelativeLayout.ALIGN_BASELINE);
        } else
            setRelativeRule(view, handler, "layout_alignBaseline", RelativeLayout.ALIGN_BASELINE);

        if (parent.containsKey("android:layout_above")) {
            setRelativeRule(view, parent.get("android:layout_above"), RelativeLayout.ABOVE);
        } else setRelativeRule(view, handler, "layout_above", RelativeLayout.ABOVE);
        if (parent.containsKey("android:layout_below")) {
            setRelativeRule(view, parent.get("android:layout_below"), RelativeLayout.BELOW);
        } else setRelativeRule(view, handler, "layout_below", RelativeLayout.BELOW);
        if (parent.containsKey("android:layout_toStartOf")) {
            setRelativeRule(view, parent.get("android:layout_toStartOf"), RelativeLayout.START_OF);
        } else setRelativeRule(view, handler, "layout_toStartOf", RelativeLayout.START_OF);
        if (parent.containsKey("android:layout_toRightOf")) {
            setRelativeRule(view, parent.get("android:layout_toRightOf"), RelativeLayout.RIGHT_OF);
        } else setRelativeRule(view, handler, "layout_toRightOf", RelativeLayout.RIGHT_OF);
        if (parent.containsKey("android:layout_toEndOf")) {
            setRelativeRule(view, parent.get("android:layout_toEndOf"), RelativeLayout.END_OF);
        } else setRelativeRule(view, handler, "layout_toEndOf", RelativeLayout.END_OF);
        if (parent.containsKey("android:layout_toLeftOf")) {
            setRelativeRule(view, parent.get("android:layout_toLeftOf"), RelativeLayout.LEFT_OF);
        } else setRelativeRule(view, handler, "layout_toLeftOf", RelativeLayout.LEFT_OF);
    }

    private void setRelativeRule(
            View view, InjectAttributeHandler handler, String attribute, int rule) {
        String referenceId = handler.getAttributeValueOf(attribute);
        if (referenceId != null && !referenceId.isEmpty()) {
            var reference = PropertiesUtil.getUnitOrPrefix(referenceId);
            if (reference != null) {
                setRelativeRule(view, reference.second, rule);
            }
        }
    }

    private void setRelativeRule(View view, String id, int rule) {
        View refView = rootLayout.findViewWithTag(id);
        if (refView != null) {
            InvokeUtil.invoke(
                    view.getLayoutParams(),
                    "addRule",
                    new Class[]{int.class, int.class},
                    rule,
                    refView.getId());
        }
    }

    private void applyVisibility(View view, InjectAttributeHandler handler) {
        String visibility = handler.getAttributeValueOf("visibility");
        if ("gone".equalsIgnoreCase(visibility)) {
            view.setVisibility(View.GONE);
        } else if ("invisible".equalsIgnoreCase(visibility)) {
            view.setVisibility(View.INVISIBLE);
        } else {
            view.setVisibility(View.VISIBLE);
        }
    }

    private float resolveAttrSizePx(String rawValue, float defaultDp) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            return wB.a(getContext(), defaultDp);
        }
        String trimmed = rawValue.trim();
        if (trimmed.startsWith("@dimen/")) {
            String dimenVal = getXmlDimen(trimmed);
            if (dimenVal != null && !dimenVal.equals(trimmed)) {
                trimmed = dimenVal.trim();
            } else {
                return wB.a(getContext(), defaultDp);
            }
        }
        var unit = PropertiesUtil.getUnitOrPrefix(trimmed);
        if (unit != null) {
            try {
                float val = Float.parseFloat(unit.second);
                String suffix = unit.first.toLowerCase();
                if ("px".equals(suffix)) {
                    return val;
                } else if ("sp".equals(suffix)) {
                    return TypedValue.applyDimension(
                            TypedValue.COMPLEX_UNIT_SP, val, getResources().getDisplayMetrics());
                } else {
                    return wB.a(getContext(), val);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        try {
            return wB.a(getContext(), Float.parseFloat(trimmed));
        } catch (NumberFormatException ignored) {
            return wB.a(getContext(), defaultDp);
        }
    }

    private int resolveAttrColor(String rawValue, int defaultColor) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            return defaultColor;
        }
        String trimmed = rawValue.trim();
        if (PropertiesUtil.isHexColor(trimmed)) {
            return PropertiesUtil.parseColor(trimmed);
        }
        if ("@android:color/transparent".equals(trimmed)) {
            return Color.TRANSPARENT;
        }
        if (colorsEditorManager != null && (trimmed.startsWith("@color/") || trimmed.startsWith("?") || trimmed.startsWith("@android:color/"))) {
            String resolved = colorsEditorManager.getColorValue(context, trimmed, 3, material3LibraryManager.canUseNightVariantColors());
            if (resolved != null && !resolved.equals(colorsEditorManager.defaultHexColor)) {
                try {
                    return PropertiesUtil.parseColor(resolved);
                } catch (Exception ignored) {
                }
            }
        }
        return defaultColor;
    }

    private void updateTextView(TextView textView, ViewBean viewBean) {
        updateTextView(textView, viewBean, new InjectAttributeHandler(viewBean));
    }

    private void updateTextView(TextView textView, ViewBean viewBean, InjectAttributeHandler injectHandler) {
        String str = viewBean.text.text;
        if (str != null && str.contains("\\n")) {
            str = viewBean.text.text.replaceAll("\\\\n", "\n");
        }
        textView.setText(str != null && str.startsWith(stringsStart) ? getXmlString(str) : str);
        String textFont = injectHandler.getAttributeValueOf("fontFamily");
        if (textFont != null && !textFont.isEmpty()) {
            if (textFont.startsWith("@font/")) {
                textFont = textFont.substring(6);
                String textFontPath =
                        new ResourceUtil(sc_id, "font").getResourcePathFromName(textFont);
                textView.setTypeface(
                        textFontPath != null
                                && !textFontPath.isEmpty()
                                && new File(textFontPath).exists()
                                ? Typeface.createFromFile(textFontPath)
                                : null,
                        viewBean.text.textType);
            } else {
                Typeface baseTypeface = switch (textFont) {
                    case "sans-serif-medium" -> Typeface.create("sans-serif-medium", viewBean.text.textType);
                    case "sans-serif-light" -> Typeface.create("sans-serif-light", viewBean.text.textType);
                    case "sans-serif-condensed" -> Typeface.create("sans-serif-condensed", viewBean.text.textType);
                    case "serif" -> Typeface.SERIF;
                    case "monospace" -> Typeface.MONOSPACE;
                    case "sans-serif" -> Typeface.SANS_SERIF;
                    default -> Typeface.create(textFont, viewBean.text.textType);
                };
                textView.setTypeface(baseTypeface, viewBean.text.textType);
            }
        } else {
            textView.setTypeface(null, viewBean.text.textType);
        }
        if (!defaultTextColors.containsKey(textView)) {
            defaultTextColors.put(textView, textView.getTextColors());
        }
        if (viewBean.text.resTextColor == null) {
            if (viewBean.text.textColor == 0xffffff) {
                ColorStateList defColors = defaultTextColors.get(textView);
                if (defColors != null) {
                    textView.setTextColor(defColors);
                }
            } else {
                textView.setTextColor(viewBean.text.textColor);
            }
        } else {
            textView.setTextColor(resolveAttrColor(viewBean.text.resTextColor, textView.getCurrentTextColor()));
        }
        if (viewBean.text.resTextSize != null && !viewBean.text.resTextSize.isEmpty()) {
            try {
                String dimenStr = getXmlDimen(viewBean.text.resTextSize);
                String numericStr = dimenStr.replaceAll("[^0-9.]", "");
                textView.setTextSize(Float.parseFloat(numericStr));
            } catch (Exception ignored) {
                textView.setTextSize(viewBean.text.textSize);
            }
        } else {
            textView.setTextSize(viewBean.text.textSize);
        }
        textView.setSingleLine(viewBean.text.singleLine != 0);
        if (viewBean.text.line > 0) {
            textView.setLines(viewBean.text.line);
        }

        String textAllCaps = injectHandler.getAttributeValueOf("textAllCaps");
        if (!textAllCaps.isEmpty()) {
            textView.setAllCaps(Boolean.parseBoolean(textAllCaps));
        }
        String maxLines = injectHandler.getAttributeValueOf("maxLines");
        if (!maxLines.isEmpty()) {
            try {
                textView.setMaxLines(Integer.parseInt(maxLines));
            } catch (NumberFormatException ignored) {}
        }
        String minLines = injectHandler.getAttributeValueOf("minLines");
        if (!minLines.isEmpty()) {
            try {
                textView.setMinLines(Integer.parseInt(minLines));
            } catch (NumberFormatException ignored) {}
        }
        String letterSpacing = injectHandler.getAttributeValueOf("letterSpacing");
        if (!letterSpacing.isEmpty()) {
            try {
                textView.setLetterSpacing(Float.parseFloat(letterSpacing));
            } catch (NumberFormatException ignored) {}
        }
        String ellipsize = injectHandler.getAttributeValueOf("ellipsize");
        if (!ellipsize.isEmpty()) {
            textView.setEllipsize(switch (ellipsize) {
                case "start" -> TextUtils.TruncateAt.START;
                case "middle" -> TextUtils.TruncateAt.MIDDLE;
                case "end" -> TextUtils.TruncateAt.END;
                case "marquee" -> TextUtils.TruncateAt.MARQUEE;
                default -> null;
            });
        }
    }

    public String getXmlString(String key) {
        if (sc_id == null) {
            return key;
        }
        String filePath = wq.b(sc_id) + "/files/resource/values/strings.xml";

        ArrayList<HashMap<String, Object>> stringsListMap = new ArrayList<>();

        StringsEditorManager stringsEditorManager = new StringsEditorManager();
        stringsEditorManager.convertXmlStringsToListMap(FileUtil.readFileIfExist(filePath), stringsListMap);

        if (key.equals("@string/app_name") && !stringsEditorManager.isXmlStringsExist(stringsListMap, "app_name")) {
            return yB.c(lC.b(sc_id), "my_app_name");
        }

        for (HashMap<String, Object> map : stringsListMap) {
            String keyValue = stringsStart + map.get("key").toString().trim();
            if (key.equals(keyValue)) {
                return map.get("text").toString();
            }
        }

        return key;
    }

    public String getXmlDimen(String key) {
        if (sc_id == null || key == null) {
            return key;
        }
        String filePath = wq.b(sc_id) + "/files/resource/values/dimens.xml";

        ArrayList<HashMap<String, Object>> dimensListMap = new ArrayList<>();

        DimensEditorManager dimensEditorManager = new DimensEditorManager();
        dimensEditorManager.convertXmlDimensToListMap(FileUtil.readFileIfExist(filePath), dimensListMap);

        for (HashMap<String, Object> map : dimensListMap) {
            String keyValue = dimensStart + map.get("key").toString().trim();
            if (key.equals(keyValue)) {
                return map.get("value").toString();
            }
        }

        return key;
    }

    private void updateEditText(EditText editText, ViewBean viewBean) {
        String str = viewBean.text.hint;
        editText.setHint(str != null && str.startsWith(stringsStart) ? getXmlString(str) : str);
        if (!defaultHintColors.containsKey(editText)) {
            defaultHintColors.put(editText, editText.getHintTextColors());
        }
        if (viewBean.text.resHintColor == null) {
            if (viewBean.text.hintColor == 0xffffff) {
                ColorStateList defHint = defaultHintColors.get(editText);
                if (defHint != null) {
                    editText.setHintTextColor(defHint);
                }
            } else {
                editText.setHintTextColor(viewBean.text.hintColor);
            }
        } else {
            editText.setHintTextColor(resolveAttrColor(viewBean.text.resHintColor, editText.getCurrentHintTextColor()));
        }
    }

    private void updateCardView(ItemCardView cardView, InjectAttributeHandler handler) {
        var bean = handler.getBean();
        String cardBackgroundColor = handler.getAttributeValueOf("cardBackgroundColor");
        String cardElevation = handler.getAttributeValueOf("cardElevation");
        String cardCornerRadius = handler.getAttributeValueOf("cardCornerRadius");
        String compatPadding = handler.getAttributeValueOf("cardUseCompatPadding");
        String strokeColor = handler.getAttributeValueOf("strokeColor");
        String strokeWidth = handler.getAttributeValueOf("strokeWidth");

        if (cardBackgroundColor.isEmpty()) {
            if (bean.layout.backgroundResColor == null) {
                cardView.setBackgroundColor(bean.layout.backgroundColor);
            } else {
                cardView.setCardBackgroundColor(resolveAttrColor(bean.layout.backgroundResColor, Color.WHITE));
            }
        } else {
            cardView.setCardBackgroundColor(resolveAttrColor(cardBackgroundColor, Color.WHITE));
        }

        cardView.setCardElevation(resolveAttrSizePx(cardElevation, 2f));
        cardView.setRadius(resolveAttrSizePx(cardCornerRadius, bean.convert.contains("Material") ? 12f : 0f));
        cardView.setUseCompatPadding(Boolean.parseBoolean(TextUtils.isEmpty(compatPadding) ? "false" : compatPadding));
        cardView.setStrokeWidth(Math.round(resolveAttrSizePx(strokeWidth, 0f)));
        cardView.setStrokeColor(resolveAttrColor(strokeColor, Color.TRANSPARENT));
    }

    private void updateCircleImageView(ItemCircleImageView imageView, InjectAttributeHandler handler) {
        String borderColor = handler.getAttributeValueOf("civ_border_color");
        String backgroundColor = handler.getAttributeValueOf("civ_circle_background_color");
        String borderWidth = handler.getAttributeValueOf("civ_border_width");
        String borderOverlay = handler.getAttributeValueOf("civ_border_overlay");

        imageView.setBorderColor(resolveAttrColor(borderColor, 0xff008dcd));
        imageView.setCircleBackgroundColor(resolveAttrColor(backgroundColor, 0xff008dcd));
        imageView.setBorderWidth(Math.round(resolveAttrSizePx(borderWidth, 3f)));
        imageView.setBorderOverlay(Boolean.parseBoolean(TextUtils.isEmpty(borderOverlay) ? "false" : borderOverlay));
    }

    private void updateTabLayout(ItemTabLayout tabLayout, InjectAttributeHandler handler) {
        String gravity = handler.getAttributeValueOf("tabGravity");
        String mode = handler.getAttributeValueOf("tabMode");
        String indicatorHeight = handler.getAttributeValueOf("tabIndicatorHeight");
        String indicatorColor = handler.getAttributeValueOf("tabIndicatorColor");
        String textColor = handler.getAttributeValueOf("tabTextColor");
        String selectedTextColor = handler.getAttributeValueOf("tabSelectedTextColor");

        tabLayout.setTabGravity(switch (gravity) {
            case "center" -> TabLayout.GRAVITY_CENTER;
            case "start" -> TabLayout.GRAVITY_START;
            default -> TabLayout.GRAVITY_FILL;
        });
        tabLayout.setTabMode(switch (mode) {
            case "auto" -> TabLayout.MODE_AUTO;
            case "scrollable" -> TabLayout.MODE_SCROLLABLE;
            default -> TabLayout.MODE_FIXED;
        });
        tabLayout.setSelectedTabIndicatorHeight(Math.round(resolveAttrSizePx(indicatorHeight, 3f)));
        tabLayout.setSelectedTabIndicatorColor(resolveAttrColor(indicatorColor, 0xffffc107));
        int tabTextColor = resolveAttrColor(textColor, 0xff57beee);
        int tabSelectedTextColor = resolveAttrColor(selectedTextColor, Color.WHITE);
        tabLayout.setTabTextColors(tabTextColor, tabSelectedTextColor);
    }

    private void updateMaterialSlider(ItemMaterialSlider slider, ViewBean viewBean, InjectAttributeHandler handler) {
        slider.applyThemeStyle(SeekBarSliderHelper.isExpressiveTheme(sc_id));

        float valueFrom = 0f;
        float valueTo = Math.max(1f, (float) viewBean.max);
        String xmlFrom = handler.getAttributeValueOf("valueFrom");
        String xmlTo = handler.getAttributeValueOf("valueTo");
        String xmlValue = handler.getAttributeValueOf("value");
        String xmlStep = handler.getAttributeValueOf("stepSize");
        try {
            if (!xmlFrom.isEmpty()) valueFrom = Float.parseFloat(xmlFrom);
        } catch (Exception ignored) {
        }
        try {
            if (!xmlTo.isEmpty()) valueTo = Float.parseFloat(xmlTo);
        } catch (Exception ignored) {
        }
        if (valueTo <= valueFrom) valueTo = valueFrom + 1f;

        float val = viewBean.progress;
        try {
            if (!xmlValue.isEmpty()) val = Float.parseFloat(xmlValue);
        } catch (Exception ignored) {
        }
        slider.setValueFrom(valueFrom);
        slider.setValueTo(valueTo);
        slider.setValue(Math.max(valueFrom, Math.min(val, valueTo)));

        try {
            if (!xmlStep.isEmpty()) {
                float step = Float.parseFloat(xmlStep);
                if (step >= 0f && (step == 0f || ((valueTo - valueFrom) % step == 0f))) {
                    slider.setStepSize(step);
                }
            }
        } catch (Exception ignored) {
        }

        String trackColor = handler.getAttributeValueOf("trackColor");
        String activeTrack = handler.getAttributeValueOf("trackColorActive");
        String inactiveTrack = handler.getAttributeValueOf("trackColorInactive");
        String thumbColor = handler.getAttributeValueOf("thumbColor");
        String haloColor = handler.getAttributeValueOf("haloColor");

        Integer resolvedThumb = null;
        if (!thumbColor.isEmpty()) {
            resolvedThumb = resolveAttrColor(thumbColor, 0);
        }
        Integer resolvedActive = null;
        if (!activeTrack.isEmpty()) {
            resolvedActive = resolveAttrColor(activeTrack, 0);
        } else if (!trackColor.isEmpty()) {
            resolvedActive = resolveAttrColor(trackColor, 0);
        }
        Integer resolvedInactive = null;
        if (!inactiveTrack.isEmpty()) {
            resolvedInactive = resolveAttrColor(inactiveTrack, 0);
        } else if (!trackColor.isEmpty()) {
            resolvedInactive = resolveAttrColor(trackColor, 0);
        }
        Integer resolvedHalo = null;
        if (!haloColor.isEmpty()) {
            resolvedHalo = resolveAttrColor(haloColor, 0);
        }
        slider.applyColorTint(resolvedThumb, resolvedActive, resolvedInactive, resolvedHalo);

        String trackHeight = handler.getAttributeValueOf("trackHeight");
        String thumbHeight = handler.getAttributeValueOf("thumbHeight");
        String thumbWidth = handler.getAttributeValueOf("thumbWidth");
        String gapSize = handler.getAttributeValueOf("thumbTrackGapSize");
        String stopSize = handler.getAttributeValueOf("trackStopIndicatorSize");
        if (!trackHeight.isEmpty()) {
            slider.setTrackHeight(Math.round(resolveAttrSizePx(trackHeight, 4f)));
        }
        if (!thumbHeight.isEmpty()) {
            slider.setThumbHeight(Math.round(resolveAttrSizePx(thumbHeight, 20f)));
        }
        if (!thumbWidth.isEmpty()) {
            slider.setThumbWidth(Math.round(resolveAttrSizePx(thumbWidth, 20f)));
        }
        if (!gapSize.isEmpty()) {
            slider.setThumbTrackGapSize(Math.round(resolveAttrSizePx(gapSize, 0f)));
        }
        if (!stopSize.isEmpty()) {
            slider.setTrackStopIndicatorSize(Math.round(resolveAttrSizePx(stopSize, 0f)));
        }
    }

    private void updateMaterialProgressIndicator(ItemMaterialProgressIndicator view, ViewBean viewBean, InjectAttributeHandler handler) {
        view.applyThemeStyle(SeekBarSliderHelper.isExpressiveTheme(sc_id));

        int maxVal = Math.max(1, viewBean.max);
        int progressVal = viewBean.progress;
        boolean indeterminate = "true".equalsIgnoreCase(viewBean.indeterminate);
        String xmlIndeterminate = handler.getAttributeValueOf("indeterminate");
        if (!xmlIndeterminate.isEmpty()) {
            indeterminate = "true".equalsIgnoreCase(xmlIndeterminate);
        }
        String xmlMax = handler.getAttributeValueOf("max");
        String xmlProgress = handler.getAttributeValueOf("progress");
        try {
            if (!xmlMax.isEmpty()) maxVal = Math.max(1, Integer.parseInt(xmlMax));
        } catch (Exception ignored) {
        }
        try {
            if (!xmlProgress.isEmpty()) progressVal = Integer.parseInt(xmlProgress);
        } catch (Exception ignored) {
        }
        view.applyProgressState(maxVal, progressVal, indeterminate);

        String indicatorColor = handler.getAttributeValueOf("indicatorColor");
        String trackColor = handler.getAttributeValueOf("trackColor");
        Integer resolvedIndicator = null;
        if (!indicatorColor.isEmpty()) {
            resolvedIndicator = resolveAttrColor(indicatorColor, 0);
        }
        Integer resolvedTrack = null;
        if (!trackColor.isEmpty()) {
            resolvedTrack = resolveAttrColor(trackColor, 0);
        }
        view.applyColorTint(resolvedIndicator, resolvedTrack);

        String trackThickness = handler.getAttributeValueOf("trackThickness");
        String trackCornerRadius = handler.getAttributeValueOf("trackCornerRadius");
        String gapSize = handler.getAttributeValueOf("indicatorTrackGapSize");
        String stopSize = handler.getAttributeValueOf("trackStopIndicatorSize");
        String indicatorSize = handler.getAttributeValueOf("indicatorSize");
        if (!trackThickness.isEmpty()) {
            view.getIndicator().setTrackThickness(Math.round(resolveAttrSizePx(trackThickness, 4f)));
        }
        if (!trackCornerRadius.isEmpty()) {
            view.getIndicator().setTrackCornerRadius(Math.round(resolveAttrSizePx(trackCornerRadius, 2f)));
        }
        if (!gapSize.isEmpty()) {
            view.getIndicator().setIndicatorTrackGapSize(Math.round(resolveAttrSizePx(gapSize, 0f)));
        }
        if (!stopSize.isEmpty() && view.getIndicator() instanceof com.google.android.material.progressindicator.LinearProgressIndicator linear) {
            linear.setTrackStopIndicatorSize(Math.round(resolveAttrSizePx(stopSize, 0f)));
        }
        if (!indicatorSize.isEmpty() && view.getIndicator() instanceof com.google.android.material.progressindicator.CircularProgressIndicator circular) {
            circular.setIndicatorSize(Math.round(resolveAttrSizePx(indicatorSize, 40f)));
        }
    }

    private void updateLoadingIndicator(ItemLoadingIndicator view, InjectAttributeHandler handler) {
        String indicatorColor = handler.getAttributeValueOf("indicatorColor");
        String containerColor = handler.getAttributeValueOf("containerColor");
        String indicatorSize = handler.getAttributeValueOf("indicatorSize");
        String containerWidth = handler.getAttributeValueOf("containerWidth");
        String containerHeight = handler.getAttributeValueOf("containerHeight");

        Integer resolvedIndicator = null;
        if (!indicatorColor.isEmpty()) {
            resolvedIndicator = resolveAttrColor(indicatorColor, 0);
        }
        Integer resolvedContainer = null;
        if (!containerColor.isEmpty()) {
            resolvedContainer = resolveAttrColor(containerColor, 0);
        }
        Integer resolvedSize = null;
        if (!indicatorSize.isEmpty()) {
            resolvedSize = Math.round(resolveAttrSizePx(indicatorSize, 38f));
        }
        Integer resolvedWidth = null;
        if (!containerWidth.isEmpty()) {
            resolvedWidth = Math.round(resolveAttrSizePx(containerWidth, 48f));
        }
        Integer resolvedHeight = null;
        if (!containerHeight.isEmpty()) {
            resolvedHeight = Math.round(resolveAttrSizePx(containerHeight, 48f));
        }
        view.applyIndicatorStyle(resolvedIndicator, resolvedContainer, resolvedSize, resolvedWidth, resolvedHeight);
    }

    private void updateMaterialDivider(ItemMaterialDivider divider, InjectAttributeHandler handler) {
        String color = handler.getAttributeValueOf("dividerColor");
        String thickness = handler.getAttributeValueOf("dividerThickness");
        String insetStart = handler.getAttributeValueOf("dividerInsetStart");
        String insetEnd = handler.getAttributeValueOf("dividerInsetEnd");
        Integer resolvedColor = null;
        if (!color.isEmpty()) {
            resolvedColor = resolveAttrColor(color, 0);
        }
        Integer resolvedThickness = null;
        if (!thickness.isEmpty()) {
            resolvedThickness = Math.round(resolveAttrSizePx(thickness, 1f));
        }
        Integer resolvedStart = null;
        if (!insetStart.isEmpty()) {
            resolvedStart = Math.round(resolveAttrSizePx(insetStart, 0f));
        }
        Integer resolvedEnd = null;
        if (!insetEnd.isEmpty()) {
            resolvedEnd = Math.round(resolveAttrSizePx(insetEnd, 0f));
        }
        divider.applyDividerStyle(resolvedColor, resolvedThickness, resolvedStart, resolvedEnd);
    }

    private void updateBottomSheetDragHandle(ItemBottomSheetDragHandleView dragHandle, InjectAttributeHandler handler) {
        String tint = handler.getAttributeValueOf("tint");
        if (tint.isEmpty()) {
            tint = handler.getAttributeValueOf("backgroundTint");
        }
        Integer resolvedTint = null;
        if (!tint.isEmpty()) {
            resolvedTint = resolveAttrColor(tint, 0);
        }
        dragHandle.applyTint(resolvedTint);
    }

    private void updateMaterialSwitch(ItemMaterialSwitch materialSwitch, ViewBean viewBean, InjectAttributeHandler handler) {
        materialSwitch.setChecked(viewBean.checked != 0);
        if (viewBean.text != null && viewBean.text.text != null) {
            materialSwitch.setText(viewBean.text.text);
        }
        String thumbTint = handler.getAttributeValueOf("thumbTint");
        String trackTint = handler.getAttributeValueOf("trackTint");
        Integer resolvedThumb = null;
        if (!thumbTint.isEmpty()) {
            resolvedThumb = resolveAttrColor(thumbTint, 0);
        }
        Integer resolvedTrack = null;
        if (!trackTint.isEmpty()) {
            resolvedTrack = resolveAttrColor(trackTint, 0);
        }
        materialSwitch.applyTint(resolvedThumb, resolvedTrack);
    }

    private void updateMaterialButton(ItemMaterialButton materialButton, ViewBean viewBean, InjectAttributeHandler handler) {
        String style = handler.getAttributeValueOf("style");
        String radius = handler.getAttributeValueOf("cornerRadius");
        String stroke = handler.getAttributeValueOf("strokeWidth");
        String strokeColor = handler.getAttributeValueOf("strokeColor");
        String backgroundTint = handler.getAttributeValueOf("backgroundTint");
        String rippleColor = handler.getAttributeValueOf("rippleColor");
        String icon = handler.getAttributeValueOf("icon");
        String iconTint = handler.getAttributeValueOf("iconTint");
        String iconSize = handler.getAttributeValueOf("iconSize");
        String iconPadding = handler.getAttributeValueOf("iconPadding");
        String iconGravity = handler.getAttributeValueOf("iconGravity");

        boolean hasExplicitBg = viewBean.layout.backgroundColor != 0xffffff
                || viewBean.layout.backgroundResColor != null
                || !backgroundTint.isEmpty();
        boolean hasExplicitTextColor = viewBean.text.textColor != 0xffffff
                || viewBean.text.resTextColor != null;

        if (!style.isEmpty()) {
            if (style.contains("OutlinedButton")) {
                if (!hasExplicitBg) {
                    materialButton.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
                }
                if (stroke.isEmpty()) {
                    materialButton.setStrokeWidth(Math.round(wB.a(getContext(), 1f)));
                }
                if (strokeColor.isEmpty()) {
                    materialButton.setStrokeColor(ColorStateList.valueOf(ThemeUtils.getColor(context, R.attr.colorOutline)));
                }
                if (!hasExplicitTextColor) {
                    materialButton.setTextColor(ThemeUtils.getColor(context, R.attr.colorPrimary));
                }
            } else if (style.contains("TextButton")) {
                if (!hasExplicitBg) {
                    materialButton.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
                }
                if (stroke.isEmpty()) {
                    materialButton.setStrokeWidth(0);
                }
                if (!hasExplicitTextColor) {
                    materialButton.setTextColor(ThemeUtils.getColor(context, R.attr.colorPrimary));
                }
            } else if (style.contains("TonalButton")) {
                if (!hasExplicitBg) {
                    materialButton.setBackgroundTintList(ColorStateList.valueOf(ThemeUtils.getColor(context, R.attr.colorSecondaryContainer)));
                }
                if (!hasExplicitTextColor) {
                    materialButton.setTextColor(ThemeUtils.getColor(context, R.attr.colorOnSecondaryContainer));
                }
            } else if (style.contains("ElevatedButton")) {
                if (!hasExplicitBg) {
                    materialButton.setBackgroundTintList(ColorStateList.valueOf(ThemeUtils.getColor(context, R.attr.colorSurfaceContainerLow)));
                }
                if (!hasExplicitTextColor) {
                    materialButton.setTextColor(ThemeUtils.getColor(context, R.attr.colorPrimary));
                }
                if (handler.getAttributeValueOf("elevation").isEmpty()) {
                    materialButton.setElevation(wB.a(getContext(), 2f));
                }
            }
        } else if (!hasExplicitBg) {
            materialButton.setBackgroundTintList(materialButton.getDefaultBackgroundTint());
        }

        if (!backgroundTint.isEmpty()) {
            materialButton.setBackgroundTintList(ColorStateList.valueOf(resolveAttrColor(backgroundTint, Color.TRANSPARENT)));
        }
        if (!stroke.isEmpty()) {
            materialButton.setStrokeWidth(Math.round(resolveAttrSizePx(stroke, 0f)));
        } else if (!style.contains("OutlinedButton")) {
            materialButton.setStrokeWidth(0);
        }
        if (!strokeColor.isEmpty()) {
            materialButton.setStrokeColor(ColorStateList.valueOf(resolveAttrColor(strokeColor, Color.TRANSPARENT)));
        }
        materialButton.setCornerRadius(Math.round(resolveAttrSizePx(radius, 8f)));
        if (!rippleColor.isEmpty()) {
            materialButton.setRippleColor(ColorStateList.valueOf(resolveAttrColor(rippleColor, Color.TRANSPARENT)));
        }

        if (!icon.isEmpty()) {
            String drawableName = PropertiesUtil.parseReferName(icon, "/");
            Drawable iconDrawable = null;
            if (drawableName != null && !drawableName.isEmpty()) {
                int builtInId = getContext().getResources().getIdentifier(drawableName, "drawable", getContext().getPackageName());
                if (builtInId != 0) {
                    iconDrawable = AppCompatResources.getDrawable(getContext(), builtInId);
                } else {
                    iconDrawable = DrawablePreviewRenderer.getDrawableFromProject(sc_id, drawableName, 0, material3LibraryManager.canUseNightVariantColors());
                }
            }
            materialButton.setIcon(iconDrawable);
        } else {
            materialButton.setIcon(null);
        }
        if (!iconTint.isEmpty()) {
            materialButton.setIconTint(ColorStateList.valueOf(resolveAttrColor(iconTint, materialButton.getCurrentTextColor())));
        } else {
            materialButton.setIconTint(materialButton.getTextColors());
        }
        if (!iconSize.isEmpty()) {
            materialButton.setIconSize(Math.round(resolveAttrSizePx(iconSize, 18f)));
        }
        if (!iconPadding.isEmpty()) {
            materialButton.setIconPadding(Math.round(resolveAttrSizePx(iconPadding, 8f)));
        }
        if (!iconGravity.isEmpty()) {
            materialButton.setIconGravity(switch (iconGravity) {
                case "start" -> com.google.android.material.button.MaterialButton.ICON_GRAVITY_START;
                case "end" -> com.google.android.material.button.MaterialButton.ICON_GRAVITY_END;
                case "textEnd" -> com.google.android.material.button.MaterialButton.ICON_GRAVITY_TEXT_END;
                case "top" -> com.google.android.material.button.MaterialButton.ICON_GRAVITY_TOP;
                case "textTop" -> com.google.android.material.button.MaterialButton.ICON_GRAVITY_TEXT_TOP;
                default -> com.google.android.material.button.MaterialButton.ICON_GRAVITY_TEXT_START;
            });
        }
    }

    private String extractAttrValue(String line, String attribute) {
        Matcher matcher = Pattern.compile("=\"([^\"]*)\"").matcher(line);
        return matcher.find() ? matcher.group(1) : "";
    }

    @NonNull
    @Override
    public String toString() {
        return getClass().getName() + "@" + Integer.toHexString(hashCode());
    }

    private record ViewInfo(Rect rect, View view, int index, int depth) {
    }
}