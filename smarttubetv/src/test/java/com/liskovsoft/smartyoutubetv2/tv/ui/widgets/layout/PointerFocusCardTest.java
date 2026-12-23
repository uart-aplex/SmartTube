package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.layout;

import android.app.Application;
import android.view.ContextThemeWrapper;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.widgets.complexcardview.ComplexImageCardView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = com.liskovsoft.smartyoutubetv2.tv.BuildConfig.ROBOLECTRIC_SDK,
        manifest = Config.NONE, application = Application.class)
public class PointerFocusCardTest {
    @Test
    public void pointerFocusOutlineReceivesSelectionState() {
        ComplexImageCardView card = new ComplexImageCardView(new ContextThemeWrapper(
                RuntimeEnvironment.getApplication(), R.style.App_Theme_Leanback_Browse));
        card.enablePointerFocus();
        card.setSelected(true);
        assertTrue(contains(card.getDrawableState(), android.R.attr.state_selected));
        assertNotNull(card.getForeground());
        card.setSelected(false);
        assertFalse(contains(card.getDrawableState(), android.R.attr.state_selected));
    }

    private boolean contains(int[] states, int state) {
        for (int value : states) {
            if (value == state) return true;
        }
        return false;
    }
}
