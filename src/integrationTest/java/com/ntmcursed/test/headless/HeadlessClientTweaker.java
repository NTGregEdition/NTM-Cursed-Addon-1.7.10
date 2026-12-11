package com.ntmcursed.test.headless;

import net.minecraft.launchwrapper.ITweaker;
import net.minecraft.launchwrapper.LaunchClassLoader;

import java.io.File;
import java.util.List;

/**
 * Secondary LaunchWrapper {@link ITweaker} used by headless macOS client integration tests.
 * <p>
 * Runs alongside {@code FMLTweaker} / {@code MixinTweaker}, attaches the Log4j2 watcher,
 * excludes {@code com.ntmcursed.test.headless.HeadlessTestErrors} from child classloading so
 * error state is shared across {@code AppClassLoader} and {@code LaunchClassLoader}, and
 * registers {@link HeadlessClientClassTransformer}.
 */
public final class HeadlessClientTweaker implements ITweaker {

    @Override
    public void acceptOptions(List<String> args, File gameDir, File assetsDir, String profile) {
        // Options are handled by primary FMLTweaker / MixinTweaker.
    }

    @Override
    public void injectIntoClassLoader(LaunchClassLoader classLoader) {
        classLoader.addTransformerExclusion("com.ntmcursed.test.headless.");
        classLoader.addClassLoaderExclusion("com.ntmcursed.test.headless.HeadlessTestErrors");
        HeadlessTestErrors.attachLog4jWatcher();
        classLoader.registerTransformer("com.ntmcursed.test.headless.HeadlessClientClassTransformer");
    }

    @Override
    public String getLaunchTarget() {
        return null;
    }

    @Override
    public String[] getLaunchArguments() {
        return new String[0];
    }
}
