package com.liskovsoft.smartyoutubetv2.common.misc;

import android.content.Context;
import android.os.SystemClock;
import android.util.AtomicFile;

import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public final class AiChannelFilter {
    private static final String LIST_URL =
            "https://raw.githubusercontent.com/Override92/AiSList/main/AiSList/aislist_blocklist.txt";
    private static final long MAX_AGE_MS = 24 * 60 * 60 * 1000L;
    private static final long RETRY_MS = 5 * 60 * 1000L;
    private static final int MAX_CHARS = 8 * 1024 * 1024;
    private static final Pattern CHANNEL_ID = Pattern.compile("UC[A-Za-z0-9_-]{22}");
    private static final Pattern HANDLE = Pattern.compile("@[\\p{L}\\p{M}\\p{N}_.-]{1,64}");
    private Set<String> mChannels = Collections.emptySet();
    private boolean mLoading;
    private long mNextAttempt;

    public boolean hides(Video video) {
        return video.videoId != null && matches(mChannels, video.channelId,
                video.mediaItem != null ? video.mediaItem.getCanonicalChannelUrl() : null,
                video.getAuthor());
    }

    public void load(Context context, Runnable onChanged) {
        long now = SystemClock.elapsedRealtime();
        if (mLoading || now < mNextAttempt) {
            return;
        }
        mLoading = true;
        File cache = new File(context.getFilesDir(), "ai-channel-blocklist.txt");
        Single.fromCallable(() -> loadList(cache))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mLoading = false;
                    mNextAttempt = SystemClock.elapsedRealtime()
                            + (result.isEmpty() ? RETRY_MS : MAX_AGE_MS);
                    if (!result.isEmpty() && !result.equals(mChannels)) {
                        mChannels = result;
                        onChanged.run();
                    }
                }, error -> {
                    mLoading = false;
                    mNextAttempt = SystemClock.elapsedRealtime() + RETRY_MS;
                });
    }

    private static Set<String> loadList(File file) throws IOException {
        AtomicFile cache = new AtomicFile(file);
        Set<String> cached = Collections.emptySet();
        if (file.isFile()) {
            try (InputStream input = cache.openRead()) {
                cached = parse(input);
            } catch (IOException ignored) {
                // Try the source if the local copy is unreadable.
            }
            if (!cached.isEmpty() && System.currentTimeMillis() - file.lastModified() < MAX_AGE_MS) {
                return cached;
            }
        }

        HttpURLConnection connection = (HttpURLConnection) new URL(LIST_URL).openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setInstanceFollowRedirects(false);
        try {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return cached;
            }
            try (InputStream input = connection.getInputStream()) {
                Set<String> channels = parse(input);
                if (channels.isEmpty()) {
                    return cached;
                }
                save(cache, channels);
                return channels;
            }
        } catch (IOException ignored) {
            return cached;
        } finally {
            connection.disconnect();
        }
    }

    private static void save(AtomicFile cache, Set<String> channels) {
        FileOutputStream output = null;
        try {
            output = cache.startWrite();
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(output, "UTF-8"));
            for (String channel : channels) {
                writer.write(channel);
                writer.newLine();
            }
            writer.flush();
            cache.finishWrite(output);
        } catch (IOException error) {
            cache.failWrite(output);
        }
    }

    static Set<String> parse(InputStream input) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, "UTF-8"));
        Set<String> channels = new HashSet<>();
        int chars = 0;
        for (String line; (line = reader.readLine()) != null;) {
            chars += line.length() + 1;
            if (chars > MAX_CHARS) {
                throw new IOException("AI channel list exceeds size limit");
            }
            String key = line.trim();
            if (CHANNEL_ID.matcher(key).matches()) {
                channels.add(key);
            } else if (HANDLE.matcher(key).matches()) {
                channels.add(key.toLowerCase(Locale.ROOT));
            }
        }
        return channels;
    }

    static boolean matches(Set<String> channels, String channelId, String canonicalUrl, String author) {
        if (channels.isEmpty()) {
            return false;
        }
        if (channelId != null && channels.contains(channelId)) {
            return true;
        }
        String handle = null;
        if (canonicalUrl != null && canonicalUrl.startsWith("/@")) {
            handle = canonicalUrl.substring(1);
        } else if (author != null && HANDLE.matcher(author).matches()) {
            handle = author;
        }
        return handle != null && channels.contains(handle.toLowerCase(Locale.ROOT));
    }
}
