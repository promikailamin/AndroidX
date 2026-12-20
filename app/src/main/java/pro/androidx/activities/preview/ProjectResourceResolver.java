package pro.androidx.activities.preview;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

import java.util.Collections;
import java.util.Map;

/**
 * Resolves Android resources (strings, colors, dimens, drawables, layouts, styles,
 * themes, fonts and arrays) from the project that owns the layout being previewed.
 */
public interface ProjectResourceResolver {

    default String resolveString(String name) {
        return null;
    }

    default Integer resolveColor(String name) {
        return null;
    }

    default ColorStateList resolveColorStateList(String name) {
        Integer color = resolveColor(name);
        return color != null ? ColorStateList.valueOf(color) : null;
    }

    default Integer resolveDimenPx(String name) {
        return null;
    }

    default Boolean resolveBoolean(String name) {
        return null;
    }

    default Integer resolveInteger(String name) {
        return null;
    }

    default Drawable resolveDrawable(String name) {
        return null;
    }

    default String resolveLayoutXml(String name) {
        return null;
    }

    default Map<String, String> resolveStyleAttributes(String styleName) {
        return Collections.emptyMap();
    }

    default Integer resolveThemeColor(String attrName) {
        return null;
    }

    default Typeface resolveFont(String name) {
        return null;
    }
}
