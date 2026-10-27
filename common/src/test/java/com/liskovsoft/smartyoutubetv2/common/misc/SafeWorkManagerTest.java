package com.liskovsoft.smartyoutubetv2.common.misc;

import com.liskovsoft.leanbackassistant.utils.SafeWorkManager;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Method;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class SafeWorkManagerTest {
    @Test
    public void missingContextAllowsOptionalWorkCancellation() {
        SafeWorkManager.getInstance(null).cancelUniqueWork("test-backup");
    }

    @Test
    public void directBootFailureIsRecognized() throws Exception {
        assertTrue(isDirectBootError("Cannot initialize WorkManager in direct boot mode"));
    }

    @Test
    public void otherConfigurationErrorsAreNotSuppressed() throws Exception {
        assertFalse(isDirectBootError("WorkManager is not initialized properly"));
        assertFalse(isDirectBootError(null));
    }

    private static boolean isDirectBootError(String message) throws Exception {
        Method method = SafeWorkManager.class.getDeclaredMethod("isDirectBootError", IllegalStateException.class);
        method.setAccessible(true);
        return (boolean) method.invoke(null, new IllegalStateException(message));
    }
}
