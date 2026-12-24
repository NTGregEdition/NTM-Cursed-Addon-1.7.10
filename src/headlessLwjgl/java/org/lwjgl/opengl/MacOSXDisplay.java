package org.lwjgl.opengl;

import org.lwjgl.LWJGLException;
import org.lwjgl.LWJGLUtil;

import java.awt.Canvas;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * Windowless macOS {@link DisplayImplementation} shim that replaces LWJGL 2.9.1's stock
 * {@code MacOSXDisplay} on the test classpath.
 * <p>
 * Avoids calling {@code nGetCurrentDisplayMode()} and creates a windowless {@link MacOSXPeerInfo}
 * with {@code use_display_bpp = false, use_window = false}, delegating viewport/FBO lifecycle and
 * synthetic input to {@link HeadlessBridge}.
 */
public final class MacOSXDisplay implements DisplayImplementation {

    private static final int GAMMA_LENGTH = 256;

    private DisplayMode initialMode;
    private DisplayMode requestedMode;
    private boolean firstUpdateAfterCreate = false;

    public MacOSXDisplay() {
    }

    private static int readDimensionProperty(String key, int fallback) {
        String raw = System.getProperty(key);
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        try {
            int parsed = Integer.parseInt(raw.trim());
            return parsed > 0 ? parsed : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @Override
    public DisplayMode init() throws LWJGLException {
        // Initialize AWT early so -Dapple.awt.UIElement=true / -Dapple.awt.BackgroundOnly=true
        // locks NSApplication as background-only (zero macOS Dock/taskbar icon) before LWJGL native GL calls.
        try {
            java.awt.Toolkit.getDefaultToolkit();
        } catch (Throwable ignored) {
        }
        int width = readDimensionProperty("ntmcursed.headless.width", HeadlessBridge.DEFAULT_WIDTH);
        int height = readDimensionProperty("ntmcursed.headless.height", HeadlessBridge.DEFAULT_HEIGHT);
        HeadlessBridge.setDimensions(width, height);
        this.initialMode = new DisplayMode(width, height, 32, 60);
        return this.initialMode;
    }

    @Override
    public PeerInfo createPeerInfo(PixelFormat pixel_format, ContextAttribs attribs) throws LWJGLException {
        PixelFormat pf = pixel_format != null ? pixel_format : new PixelFormat();
        return new HeadlessMacOSXPeerInfo(pf, attribs);
    }

    @Override
    public void createWindow(DrawableLWJGL drawable, DisplayMode mode, Canvas parent, int x, int y) throws LWJGLException {
        if (mode != null) {
            HeadlessBridge.setDimensions(mode.getWidth(), mode.getHeight());
        }
        HeadlessBridge.clearResized();
        HeadlessBridge.resetCloseRequested();
        this.firstUpdateAfterCreate = true;
    }

    @Override
    public void destroyWindow() {
        this.firstUpdateAfterCreate = false;
        HeadlessBridge.destroy();
    }

    @Override
    public void switchDisplayMode(DisplayMode mode) throws LWJGLException {
        this.requestedMode = mode;
        if (mode != null) {
            HeadlessBridge.setDimensions(mode.getWidth(), mode.getHeight());
        }
    }

    @Override
    public void resetDisplayMode() {
        this.requestedMode = null;
        if (this.initialMode != null) {
            HeadlessBridge.setDimensions(this.initialMode.getWidth(), this.initialMode.getHeight());
        }
    }

    @Override
    public int getGammaRampLength() {
        return GAMMA_LENGTH;
    }

    @Override
    public void setGammaRamp(FloatBuffer gammaRamp) throws LWJGLException {
        // No physical display gamma ramp in headless mode.
    }

    @Override
    public String getAdapter() {
        return null;
    }

    @Override
    public String getVersion() {
        return null;
    }

    @Override
    public void setTitle(String title) {
        // No OS window title in headless mode.
    }

    @Override
    public boolean isCloseRequested() {
        return HeadlessBridge.consumeCloseRequested();
    }

    @Override
    public boolean isVisible() {
        return true;
    }

    @Override
    public boolean isActive() {
        return HeadlessBridge.isActive();
    }

    @Override
    public boolean isDirty() {
        return false;
    }

    @Override
    public void update() {
        try {
            if (ContextGL.getCurrentContext() != null) {
                int fbo = HeadlessBridge.ensureAndGetDefaultFbo();
                if (fbo != 0) {
                    HeadlessBridge.bindDefaultFboIfCurrentZero();
                }
                if (this.firstUpdateAfterCreate) {
                    this.firstUpdateAfterCreate = false;
                    // DrawableGL.initContext() executes glClear() before Display.update() creates/binds
                    // the offscreen default FBO; drain GL_INVALID_FRAMEBUFFER_OPERATION from FBO 0.
                    int err;
                    while ((err = GL11.glGetError()) != GL11.GL_NO_ERROR) {
                        if (err != GL30.GL_INVALID_FRAMEBUFFER_OPERATION) {
                            LWJGLUtil.log("GL error during headless Display.create(): " + err);
                        }
                    }
                }
                GL11.glFlush();
            }
        } catch (Throwable t) {
            LWJGLUtil.log("Error in headless MacOSXDisplay.update(): " + t);
        }
    }

    @Override
    public void reshape(int x, int y, int width, int height) {
        HeadlessBridge.markResized(width, height);
    }

    @Override
    public DisplayMode[] getAvailableDisplayModes() throws LWJGLException {
        List<DisplayMode> modes = new ArrayList<DisplayMode>();
        DisplayMode desktop = Display.getDesktopDisplayMode();
        if (desktop != null) {
            modes.add(desktop);
        }
        addModeIfMissing(modes, new DisplayMode(854, 480, 32, 60));
        addModeIfMissing(modes, new DisplayMode(1280, 720, 32, 60));
        addModeIfMissing(modes, new DisplayMode(1920, 1080, 32, 60));
        return modes.toArray(new DisplayMode[modes.size()]);
    }

    private static void addModeIfMissing(List<DisplayMode> modes, DisplayMode candidate) {
        if (!modes.contains(candidate)) {
            modes.add(candidate);
        }
    }

    @Override
    public int getPbufferCapabilities() {
        return 1;
    }

    @Override
    public boolean isBufferLost(PeerInfo handle) {
        return false;
    }

    @Override
    public PeerInfo createPbuffer(int width, int height, PixelFormat pixel_format, ContextAttribs attribs,
                                  IntBuffer pbufferAttribs, IntBuffer pbufferCaps) throws LWJGLException {
        return new MacOSXPbufferPeerInfo(width, height, pixel_format != null ? pixel_format : new PixelFormat(), attribs);
    }

    @Override
    public void setPbufferAttrib(PeerInfo handle, int attrib, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void bindTexImageToPbuffer(PeerInfo handle, int buffer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void releaseTexImageFromPbuffer(PeerInfo handle, int buffer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int setIcon(ByteBuffer[] icons) {
        return 0;
    }

    @Override
    public void setResizable(boolean resizable) {
        // No OS window chrome in headless mode.
    }

    @Override
    public boolean wasResized() {
        return HeadlessBridge.consumeResized();
    }

    @Override
    public int getWidth() {
        return HeadlessBridge.getWidth();
    }

    @Override
    public int getHeight() {
        return HeadlessBridge.getHeight();
    }

    @Override
    public int getX() {
        return 0;
    }

    @Override
    public int getY() {
        return 0;
    }

    @Override
    public float getPixelScaleFactor() {
        return 1.0f;
    }

    @Override
    public boolean hasWheel() {
        return true;
    }

    @Override
    public int getButtonCount() {
        return HeadlessBridge.MOUSE_BUTTON_COUNT;
    }

    @Override
    public void createMouse() throws LWJGLException {
        HeadlessBridge.setMouseGrabbed(false);
    }

    @Override
    public void destroyMouse() {
        HeadlessBridge.setMouseGrabbed(false);
    }

    @Override
    public void pollMouse(IntBuffer coord_buffer, ByteBuffer buttons) {
        HeadlessBridge.pollMouse(coord_buffer, buttons);
    }

    @Override
    public void readMouse(ByteBuffer readBuffer) {
        HeadlessBridge.readMouse(readBuffer);
    }

    @Override
    public void grabMouse(boolean grab) {
        HeadlessBridge.setMouseGrabbed(grab);
    }

    @Override
    public int getNativeCursorCapabilities() {
        return 0;
    }

    @Override
    public void setCursorPosition(int x, int y) {
        HeadlessBridge.setCursorPosition(x, y);
    }

    @Override
    public void setNativeCursor(Object handle) throws LWJGLException {
        // Native cursors disabled (getNativeCursorCapabilities() == 0).
    }

    @Override
    public int getMinCursorSize() {
        return 1;
    }

    @Override
    public int getMaxCursorSize() {
        return Math.max(1, Math.min(HeadlessBridge.getWidth(), HeadlessBridge.getHeight()) / 2);
    }

    @Override
    public void createKeyboard() throws LWJGLException {
        // Synthetic queue is always available via HeadlessBridge.
    }

    @Override
    public void destroyKeyboard() {
        // No OS listener to unregister.
    }

    @Override
    public void pollKeyboard(ByteBuffer keyDownBuffer) {
        HeadlessBridge.pollKeyboard(keyDownBuffer);
    }

    @Override
    public void readKeyboard(ByteBuffer readBuffer) {
        HeadlessBridge.readKeyboard(readBuffer);
    }

    @Override
    public Object createCursor(int width, int height, int xHotspot, int yHotspot, int numImages,
                               IntBuffer images, IntBuffer delays) throws LWJGLException {
        throw new LWJGLException("Native cursors are not supported in headless mode");
    }

    @Override
    public void destroyCursor(Object cursorHandle) {
        // No-op.
    }

    @Override
    public boolean isInsideWindow() {
        return HeadlessBridge.isActive();
    }

    private static final class HeadlessMacOSXPeerInfo extends MacOSXPeerInfo {

        HeadlessMacOSXPeerInfo(PixelFormat pixelFormat, ContextAttribs attribs) throws LWJGLException {
            super(pixelFormat, attribs, false, false, false, false);
        }

        @Override
        protected void doLockAndInitHandle() throws LWJGLException {
            // Windowless peer info does not bind an AWT Canvas or NSWindow.
        }

        @Override
        protected void doUnlock() throws LWJGLException {
            // No-op.
        }
    }
}
