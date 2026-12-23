package com.liskovsoft.smartyoutubetv2.tv.ui.main;

import android.icu.text.Transliterator;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import android.util.LruCache;
import android.widget.Toast;
import com.google.android.exoplayer2.text.webvtt.WebvttCue;
import com.google.android.exoplayer2.text.webvtt.WebvttDecoder;
import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.Translator;
import com.google.mlkit.nl.translate.TranslatorOptions;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.PlaybackPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.views.PlaybackView;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.selector.FormatItem;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

public final class TranslateApplication extends MainApplication {
    private static final String TAG = "LocalCaptions";
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final LruCache<String, String> cache = new LruCache<>(800);
    private final AtomicReference<Runnable> pending = new AtomicReference<>();
    private Translator model;
    private Transliterator traditional;
    private int hits, requests;
    private String modelLanguage;
    private String failedLanguage;

    @Override public void onCreate() {
        super.onCreate();
        if (!getPackageName().equals(getProcessName())) return;
        WebvttDecoder.translator = this::lookup;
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

    private boolean prepare(String source) {
        if (source.equals("zh")) return true;
        if (source.equals(modelLanguage)) return true;
        if (source.equals(failedLanguage)) return false;
        String code = com.google.mlkit.nl.translate.TranslateLanguage.fromLanguageTag(source);
        if (code == null) {
            failedLanguage = source;
            notice("Unsupported offline language: " + source);
            return false;
        }
        if (model != null) model.close();
        modelLanguage = null;
        model = null;
        try {
            long start = SystemClock.elapsedRealtime();
            model = Translation.getClient(new TranslatorOptions.Builder()
                    .setSourceLanguage(code).setTargetLanguage("zh").build());
            Tasks.await(model.downloadModelIfNeeded(new DownloadConditions.Builder().build()));
            modelLanguage = source;
            failedLanguage = null;
            Log.i(TAG, "Ready source=" + source + " ms=" + (SystemClock.elapsedRealtime() - start));
            notice("YouTube translation unavailable. Offline: " + source + " > zh");
            return true;
        } catch (Exception e) {
            failedLanguage = source;
            notice("Offline translation unavailable: " + source);
            Log.w(TAG, "Model failed: " + e.getClass().getSimpleName());
            return false;
        }
    }

    private void notice(String text) {
        new android.os.Handler(getMainLooper()).post(() ->
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show());
    }

    private WebvttCue lookup(String language, List<WebvttCue> cues, int index) {
        WebvttCue original = cues.get(index);
        if (requests == 0) Log.i(TAG, "Track=" + language + " count=" + cues.size());
        requests++;
        // Coalesce updates; never block playback or queue stale work after seeks.
        if (pending.getAndSet(() -> prefetch(language, cues, index)) == null) {
            worker.execute(() -> {
                Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                Runnable next;
                while ((next = pending.get()) != null) {
                    next.run();
                    if (pending.compareAndSet(next, null)) break;
                }
            });
        }
        String translated = cache.get(language + ":" + String.valueOf(original.text).trim());
        if (translated == null) return original;
        if (++hits <= 3 || hits % 10 == 0) Log.i(TAG, "Displayed=" + hits + " requests=" + requests);
        return new WebvttCue(original.startTime, original.endTime, translated);
    }

    private void prefetch(String language, List<WebvttCue> cues, int index) {
        Runnable current = pending.get();
        String source = language.split(":", 2)[0].split("-", 2)[0].toLowerCase(Locale.ROOT);
        if (!prepare(source)) return;
        boolean hant = language.toLowerCase(Locale.ROOT).endsWith(":zh-hant");
        long end = cues.get(index).startTime + 60000000L;
        for (int i = index; i < cues.size() && i < index + 60 && current == pending.get(); i++) {
            WebvttCue cue = cues.get(i);
            if (cue.startTime > end) break;
            String text = String.valueOf(cue.text).trim();
            String key = language + ":" + text;
            if (text.isEmpty() || text.length() > 1000 || cache.get(key) != null) continue;
            try {
                long start = SystemClock.elapsedRealtime();
                String result = source.equals("zh") ? text : Tasks.await(model.translate(text)).trim();
                if (hant) {
                    if (traditional == null) traditional = Transliterator.getInstance("Simplified-Traditional");
                    result = traditional.transliterate(result);
                }
                if (!result.isEmpty()) cache.put(key, result);
                if (cache.size() <= 3 || cache.size() % 20 == 0)
                    Log.i(TAG, "Cached=" + cache.size() + " ms=" + (SystemClock.elapsedRealtime() - start)
                            + " han=" + result.matches("(?s).*[\\p{IsHan}].*"));
            } catch (Exception e) {
                Log.w(TAG, "Translation failed: " + e.getClass().getSimpleName());
                break;
            }
        }
    }
}
