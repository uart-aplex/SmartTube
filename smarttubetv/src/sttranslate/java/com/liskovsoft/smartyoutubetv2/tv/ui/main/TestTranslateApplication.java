package com.liskovsoft.smartyoutubetv2.tv.ui.main;

import android.util.Log;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.PlaybackPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.views.PlaybackView;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.selector.FormatItem;
import java.util.List;

public final class TestTranslateApplication extends TranslateApplication {
    @Override public void onCreate() {
        super.onCreate();
        if (!getPackageName().equals(getProcessName())) return;
        new android.os.Handler(getMainLooper()).post(() -> selectChinese(60));
    }

    // In this test flavor, exercise native Chinese first and YouTube translations second.
    private void selectChinese(int attempts) {
        PlaybackView player = PlaybackPresenter.instance(this).getPlayer();
        List<FormatItem> tracks = player == null ? null : player.getSubtitleFormats();
        if (tracks != null && tracks.size() > 1 && player.isPlaying() && player.getPositionMs() >= 5000) {
            FormatItem best = null;
            int bestRank = Integer.MAX_VALUE;
            for (FormatItem track : tracks) {
                if (track.isDefault() || track.getTrack() == null || track.getTrack().format == null) continue;
                String code = track.getTrack().format.label;
                if (code == null) continue;
                int rank = "zh-Hant".equalsIgnoreCase(code) || "zh-TW".equalsIgnoreCase(code) ? 0
                        : "zh".equalsIgnoreCase(code) ? 1
                        : "zh-Hans".equalsIgnoreCase(code) || "zh-CN".equalsIgnoreCase(code) ? 2 : -1;
                if (rank < 0) continue;
                if (track.isSelected()) return;
                if (track.getLanguage() != null && track.getLanguage().endsWith("*")) rank += 3;
                if (rank < bestRank) {
                    bestRank = rank;
                    best = track;
                }
            }
            if (best != null) {
                Log.i(TAG, "Selecting " + best.getTrack().format.label);
                player.setFormat(best);
            }
            return;
        }
        if (attempts > 0) new android.os.Handler(getMainLooper())
                .postDelayed(() -> selectChinese(attempts - 1), 1000);
    }
}
