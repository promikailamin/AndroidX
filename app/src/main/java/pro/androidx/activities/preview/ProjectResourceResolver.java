package pro.androidx.activities.preview;

import android.graphics.drawable.Drawable;

import java.util.Collections;
import java.util.Map;

/**
 * Resolves @string, @color, @dimen, @drawable, @layout, and @style references
 * from a user's Android project directory.
 */
public interface ProjectResourceResolver {

    default String resolveString(String name) {
        return null;
    }

    default Integer resolveColor(String name) {
        return null;
    }

    default Integer resolveDimenPx(String name) {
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
}
