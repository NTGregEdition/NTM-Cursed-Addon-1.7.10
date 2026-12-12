package org.lwjgl.opengl;

import org.lwjgl.input.Keyboard;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayDeque;

/**
 * Shared state and offscreen FBO/input bridge between the headless {@link MacOSXDisplay} shim
 * and integration tests.
 * <p>
 * Has zero Minecraft/Forge dependencies and lives in {@code org.lwjgl.opengl}, which
 * {@code LaunchClassLoader} excludes from child-first loading so AppClassLoader test code
 * and LaunchClassLoader game code share the exact same state.
 */
public final class HeadlessBridge {

    public static final int DEFAULT_WIDTH = 854;
    public static final int DEFAULT_HEIGHT = 480;
    public static final int MOUSE_BUTTON_COUNT = 5;
    public static final int MOUSE_EVENT_SIZE = 22;
    public static final int KEY_EVENT_SIZE = 18;

    private static final int FBO_MODE_NONE = -1;
    private static final int FBO_MODE_GL30 = 0;
    private static final int FBO_MODE_ARB = 1;
    private static final int FBO_MODE_EXT = 2;

    private static final Object INPUT_LOCK = new Object();

    private static volatile int width = DEFAULT_WIDTH;
    private static volatile int height = DEFAULT_HEIGHT;
    private static volatile boolean active = true;
    private static volatile boolean closeRequested = false;
    private static volatile boolean resized = false;

    private static int defaultFboId = 0;
    private static int colorTexId = 0;
    private static int depthRboId = 0;
    private static int fboWidth = 0;
    private static int fboHeight = 0;
    private static int fboMode = FBO_MODE_NONE;

    private static int mouseX = 0;
    private static int mouseY = 0;
    private static int accumDx = 0;
    private static int accumDy = 0;
    private static int accumDwheel = 0;
    private static boolean mouseGrabbed = false;
    private static final byte[] mouseButtons = new byte[MOUSE_BUTTON_COUNT];
    private static final ArrayDeque<MouseEventRecord> mouseQueue = new ArrayDeque<MouseEventRecord>();

    private static final byte[] keyDown = new byte[Keyboard.KEYBOARD_SIZE];
    private static final ArrayDeque<KeyEventRecord> keyQueue = new ArrayDeque<KeyEventRecord>();

    private HeadlessBridge() {
    }

    public static final class MouseEventRecord {
        public final byte button;
        public final byte state;
        public final int x;
        public final int y;
        public final int dx;
        public final int dy;
        public final int dwheel;
        public final long nanos;

        public MouseEventRecord(byte button, byte state, int x, int y, int dx, int dy, int dwheel, long nanos) {
            this.button = button;
            this.state = state;
            this.x = x;
            this.y = y;
            this.dx = dx;
            this.dy = dy;
            this.dwheel = dwheel;
            this.nanos = nanos;
        }
    }

    public static final class KeyEventRecord {
        public final int keyCode;
        public final byte state;
        public final int character;
        public final long nanos;
        public final byte repeat;

        public KeyEventRecord(int keyCode, byte state, int character, long nanos, byte repeat) {
            this.keyCode = keyCode;
            this.state = state;
            this.character = character;
            this.nanos = nanos;
            this.repeat = repeat;
        }
    }

    public static int getWidth() {
        return width;
    }

    public static int getHeight() {
        return height;
    }

    public static synchronized void setDimensions(int w, int h) {
        int clampedW = Math.max(1, w);
        int clampedH = Math.max(1, h);
        if (clampedW != width || clampedH != height) {
            width = clampedW;
            height = clampedH;
            resized = true;
        }
    }

    static synchronized void markResized(int w, int h) {
        int clampedW = Math.max(1, w);
        int clampedH = Math.max(1, h);
        if (clampedW != width || clampedH != height) {
            width = clampedW;
            height = clampedH;
            resized = true;
        }
    }

    static synchronized void clearResized() {
        resized = false;
    }

    static synchronized boolean consumeResized() {
        boolean r = resized;
        resized = false;
        return r;
    }

    public static boolean isActive() {
        return active;
    }

    public static void setActive(boolean isActive) {
        active = isActive;
    }

    public static boolean isCloseRequested() {
        return closeRequested;
    }

    public static void requestClose() {
        closeRequested = true;
    }

    public static synchronized void resetCloseRequested() {
        closeRequested = false;
    }

    static synchronized boolean consumeCloseRequested() {
        boolean requested = closeRequested;
        closeRequested = false;
        return requested;
    }

    public static synchronized int getDefaultFboId() {
        return defaultFboId;
    }

    public static synchronized int getColorTexId() {
        return colorTexId;
    }

    /**
     * Redirect helper usable directly or via {@link #ensureAndGetDefaultFbo()}.
     */
    public static int resolveFramebuffer(int framebuffer) {
        return framebuffer == 0 ? ensureAndGetDefaultFbo() : framebuffer;
    }

    /**
     * Lazily creates or resizes the offscreen RGBA8 + DEPTH24 FBO that stands in for default
     * framebuffer {@code 0} in windowless macOS contexts.
     */
    public static synchronized int ensureAndGetDefaultFbo() {
        final int targetW = Math.max(1, width);
        final int targetH = Math.max(1, height);
        if (defaultFboId != 0 && fboWidth == targetW && fboHeight == targetH) {
            return defaultFboId;
        }

        ContextCapabilities caps = safeGetCapabilities();
        if (caps == null) {
            return 0;
        }

        int mode = selectFboMode(caps);
        if (mode == FBO_MODE_NONE) {
            return 0;
        }

        int prevFbo = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
        int prevTex = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int prevRbo = GL11.glGetInteger(GL30.GL_RENDERBUFFER_BINDING);
        int oldDefaultFbo = defaultFboId;

        deleteFboObjects(fboMode != FBO_MODE_NONE ? fboMode : mode);

        int newTex = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, newTex);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, targetW, targetH, 0,
                GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);

        int newRbo = genRenderbuffer(mode);
        bindRenderbuffer(mode, newRbo);
        renderbufferStorage(mode, GL14.GL_DEPTH_COMPONENT24, targetW, targetH);

        int newFbo = genFramebuffer(mode);
        bindFramebuffer(mode, GL30.GL_FRAMEBUFFER, newFbo);
        framebufferTexture2D(mode, GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, newTex, 0);
        framebufferRenderbuffer(mode, GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL30.GL_RENDERBUFFER, newRbo);

        int status = checkFramebufferStatus(mode, GL30.GL_FRAMEBUFFER);
        if (status != GL30.GL_FRAMEBUFFER_COMPLETE) {
            bindFramebuffer(mode, GL30.GL_FRAMEBUFFER, prevFbo != oldDefaultFbo ? prevFbo : 0);
            bindRenderbuffer(mode, prevRbo);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
            deleteFramebuffer(mode, newFbo);
            deleteRenderbuffer(mode, newRbo);
            GL11.glDeleteTextures(newTex);
            throw new IllegalStateException("Headless offscreen FBO incomplete: 0x" + Integer.toHexString(status));
        }

        defaultFboId = newFbo;
        colorTexId = newTex;
        depthRboId = newRbo;
        fboWidth = targetW;
        fboHeight = targetH;
        fboMode = mode;

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
        bindRenderbuffer(mode, prevRbo);
        if (prevFbo != 0 && prevFbo != oldDefaultFbo) {
            bindFramebuffer(mode, GL30.GL_FRAMEBUFFER, prevFbo);
        } else {
            bindFramebuffer(mode, GL30.GL_FRAMEBUFFER, defaultFboId);
        }

        return defaultFboId;
    }

    static synchronized void bindDefaultFboIfCurrentZero() {
        if (defaultFboId == 0 || fboMode == FBO_MODE_NONE) {
            return;
        }
        if (safeGetCapabilities() == null) {
            return;
        }
        if (GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING) == 0) {
            bindFramebuffer(fboMode, GL30.GL_FRAMEBUFFER, defaultFboId);
        }
    }

    public static synchronized void destroy() {
        int mode = fboMode;
        if (defaultFboId != 0 || colorTexId != 0 || depthRboId != 0) {
            try {
                if (ContextGL.getCurrentContext() != null && safeGetCapabilities() != null) {
                    if (mode == FBO_MODE_NONE) {
                        mode = selectFboMode(safeGetCapabilities());
                    }
                    if (mode != FBO_MODE_NONE) {
                        int prevFbo = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
                        if (prevFbo == defaultFboId) {
                            bindFramebuffer(mode, GL30.GL_FRAMEBUFFER, 0);
                        }
                        deleteFboObjects(mode);
                    }
                }
            } catch (Throwable ignored) {
                // Context may already have been released/destroyed during Display.destroy().
            }
        }
        defaultFboId = 0;
        colorTexId = 0;
        depthRboId = 0;
        fboWidth = 0;
        fboHeight = 0;
        fboMode = FBO_MODE_NONE;
    }

    private static ContextCapabilities safeGetCapabilities() {
        if (ContextGL.getCurrentContext() == null) {
            return null;
        }
        try {
            return GLContext.getCapabilities();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static int selectFboMode(ContextCapabilities caps) {
        if (caps == null) {
            return FBO_MODE_NONE;
        }
        if (caps.OpenGL30) {
            return FBO_MODE_GL30;
        }
        if (caps.GL_ARB_framebuffer_object) {
            return FBO_MODE_ARB;
        }
        if (caps.GL_EXT_framebuffer_object) {
            return FBO_MODE_EXT;
        }
        return FBO_MODE_NONE;
    }

    private static void deleteFboObjects(int mode) {
        if (defaultFboId != 0 && mode != FBO_MODE_NONE) {
            deleteFramebuffer(mode, defaultFboId);
        }
        if (depthRboId != 0 && mode != FBO_MODE_NONE) {
            deleteRenderbuffer(mode, depthRboId);
        }
        if (colorTexId != 0) {
            GL11.glDeleteTextures(colorTexId);
        }
        defaultFboId = 0;
        depthRboId = 0;
        colorTexId = 0;
    }

    private static int genFramebuffer(int mode) {
        switch (mode) {
            case FBO_MODE_GL30:
                return GL30.glGenFramebuffers();
            case FBO_MODE_ARB:
                return ARBFramebufferObject.glGenFramebuffers();
            case FBO_MODE_EXT:
                return EXTFramebufferObject.glGenFramebuffersEXT();
            default:
                return 0;
        }
    }

    private static void bindFramebuffer(int mode, int target, int fbo) {
        switch (mode) {
            case FBO_MODE_GL30:
                GL30.glBindFramebuffer(target, fbo);
                break;
            case FBO_MODE_ARB:
                ARBFramebufferObject.glBindFramebuffer(target, fbo);
                break;
            case FBO_MODE_EXT:
                EXTFramebufferObject.glBindFramebufferEXT(target, fbo);
                break;
            default:
                break;
        }
    }

    private static void deleteFramebuffer(int mode, int fbo) {
        switch (mode) {
            case FBO_MODE_GL30:
                GL30.glDeleteFramebuffers(fbo);
                break;
            case FBO_MODE_ARB:
                ARBFramebufferObject.glDeleteFramebuffers(fbo);
                break;
            case FBO_MODE_EXT:
                EXTFramebufferObject.glDeleteFramebuffersEXT(fbo);
                break;
            default:
                break;
        }
    }

    private static int genRenderbuffer(int mode) {
        switch (mode) {
            case FBO_MODE_GL30:
                return GL30.glGenRenderbuffers();
            case FBO_MODE_ARB:
                return ARBFramebufferObject.glGenRenderbuffers();
            case FBO_MODE_EXT:
                return EXTFramebufferObject.glGenRenderbuffersEXT();
            default:
                return 0;
        }
    }

    private static void bindRenderbuffer(int mode, int rbo) {
        switch (mode) {
            case FBO_MODE_GL30:
                GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, rbo);
                break;
            case FBO_MODE_ARB:
                ARBFramebufferObject.glBindRenderbuffer(ARBFramebufferObject.GL_RENDERBUFFER, rbo);
                break;
            case FBO_MODE_EXT:
                EXTFramebufferObject.glBindRenderbufferEXT(EXTFramebufferObject.GL_RENDERBUFFER_EXT, rbo);
                break;
            default:
                break;
        }
    }

    private static void renderbufferStorage(int mode, int internalFormat, int w, int h) {
        switch (mode) {
            case FBO_MODE_GL30:
                GL30.glRenderbufferStorage(GL30.GL_RENDERBUFFER, internalFormat, w, h);
                break;
            case FBO_MODE_ARB:
                ARBFramebufferObject.glRenderbufferStorage(ARBFramebufferObject.GL_RENDERBUFFER, internalFormat, w, h);
                break;
            case FBO_MODE_EXT:
                EXTFramebufferObject.glRenderbufferStorageEXT(EXTFramebufferObject.GL_RENDERBUFFER_EXT, internalFormat, w, h);
                break;
            default:
                break;
        }
    }

    private static void deleteRenderbuffer(int mode, int rbo) {
        switch (mode) {
            case FBO_MODE_GL30:
                GL30.glDeleteRenderbuffers(rbo);
                break;
            case FBO_MODE_ARB:
                ARBFramebufferObject.glDeleteRenderbuffers(rbo);
                break;
            case FBO_MODE_EXT:
                EXTFramebufferObject.glDeleteRenderbuffersEXT(rbo);
                break;
            default:
                break;
        }
    }

    private static void framebufferTexture2D(int mode, int target, int attachment, int textarget, int texture, int level) {
        switch (mode) {
            case FBO_MODE_GL30:
                GL30.glFramebufferTexture2D(target, attachment, textarget, texture, level);
                break;
            case FBO_MODE_ARB:
                ARBFramebufferObject.glFramebufferTexture2D(target, attachment, textarget, texture, level);
                break;
            case FBO_MODE_EXT:
                EXTFramebufferObject.glFramebufferTexture2DEXT(target, attachment, textarget, texture, level);
                break;
            default:
                break;
        }
    }

    private static void framebufferRenderbuffer(int mode, int target, int attachment, int rboTarget, int rbo) {
        switch (mode) {
            case FBO_MODE_GL30:
                GL30.glFramebufferRenderbuffer(target, attachment, rboTarget, rbo);
                break;
            case FBO_MODE_ARB:
                ARBFramebufferObject.glFramebufferRenderbuffer(target, attachment, rboTarget, rbo);
                break;
            case FBO_MODE_EXT:
                EXTFramebufferObject.glFramebufferRenderbufferEXT(target, attachment, rboTarget, rbo);
                break;
            default:
                break;
        }
    }

    private static int checkFramebufferStatus(int mode, int target) {
        switch (mode) {
            case FBO_MODE_GL30:
                return GL30.glCheckFramebufferStatus(target);
            case FBO_MODE_ARB:
                return ARBFramebufferObject.glCheckFramebufferStatus(target);
            case FBO_MODE_EXT:
                return EXTFramebufferObject.glCheckFramebufferStatusEXT(target);
            default:
                return 0;
        }
    }

    // -------------------------------------------------------------------------
    // Synthetic mouse input (LWJGL bottom-left origin coordinates)
    // -------------------------------------------------------------------------

    public static void moveMouse(int x, int y) {
        synchronized (INPUT_LOCK) {
            int dx = x - mouseX;
            int dy = y - mouseY;
            mouseX = x;
            mouseY = y;
            accumDx += dx;
            accumDy += dy;
            mouseQueue.addLast(new MouseEventRecord((byte) -1, (byte) 0, x, y, dx, dy, 0, System.nanoTime()));
        }
    }

    public static void pressMouse(int button, int x, int y) {
        setMouseButton(button, true, x, y);
    }

    public static void releaseMouse(int button, int x, int y) {
        setMouseButton(button, false, x, y);
    }

    public static void clickMouse(int button, int x, int y) {
        synchronized (INPUT_LOCK) {
            setMouseButtonLocked(button, true, x, y);
            setMouseButtonLocked(button, false, x, y);
        }
    }

    public static void setMouseButton(int button, boolean down, int x, int y) {
        synchronized (INPUT_LOCK) {
            setMouseButtonLocked(button, down, x, y);
        }
    }

    private static void setMouseButtonLocked(int button, boolean down, int x, int y) {
        int dx = x - mouseX;
        int dy = y - mouseY;
        if (dx != 0 || dy != 0) {
            mouseX = x;
            mouseY = y;
            accumDx += dx;
            accumDy += dy;
        }
        if (button >= 0 && button < MOUSE_BUTTON_COUNT) {
            mouseButtons[button] = (byte) (down ? 1 : 0);
        }
        mouseQueue.addLast(new MouseEventRecord((byte) button, (byte) (down ? 1 : 0),
                x, y, dx, dy, 0, System.nanoTime()));
    }

    public static void scrollMouse(int dwheel, int x, int y) {
        synchronized (INPUT_LOCK) {
            int dx = x - mouseX;
            int dy = y - mouseY;
            if (dx != 0 || dy != 0) {
                mouseX = x;
                mouseY = y;
                accumDx += dx;
                accumDy += dy;
            }
            accumDwheel += dwheel;
            mouseQueue.addLast(new MouseEventRecord((byte) -1, (byte) 0,
                    x, y, dx, dy, dwheel, System.nanoTime()));
        }
    }

    static void setCursorPosition(int x, int y) {
        synchronized (INPUT_LOCK) {
            mouseX = x;
            mouseY = y;
        }
    }

    static void setMouseGrabbed(boolean grabbed) {
        synchronized (INPUT_LOCK) {
            mouseGrabbed = grabbed;
            accumDx = 0;
            accumDy = 0;
        }
    }

    static void pollMouse(IntBuffer coordBuffer, ByteBuffer buttonsBuffer) {
        synchronized (INPUT_LOCK) {
            if (coordBuffer != null && coordBuffer.capacity() >= 3) {
                if (mouseGrabbed) {
                    coordBuffer.put(0, accumDx);
                    coordBuffer.put(1, accumDy);
                } else {
                    coordBuffer.put(0, mouseX);
                    coordBuffer.put(1, mouseY);
                }
                coordBuffer.put(2, accumDwheel);
            }
            accumDx = 0;
            accumDy = 0;
            accumDwheel = 0;
            if (buttonsBuffer != null) {
                int pos = buttonsBuffer.position();
                int len = Math.min(buttonsBuffer.remaining(), mouseButtons.length);
                buttonsBuffer.put(mouseButtons, 0, len);
                buttonsBuffer.position(pos);
            }
        }
    }

    static void readMouse(ByteBuffer readBuffer) {
        if (readBuffer == null) {
            return;
        }
        synchronized (INPUT_LOCK) {
            while (readBuffer.remaining() >= MOUSE_EVENT_SIZE && !mouseQueue.isEmpty()) {
                MouseEventRecord rec = mouseQueue.removeFirst();
                readBuffer.put(rec.button);
                readBuffer.put(rec.state);
                if (mouseGrabbed) {
                    readBuffer.putInt(rec.dx);
                    readBuffer.putInt(rec.dy);
                } else {
                    readBuffer.putInt(rec.x);
                    readBuffer.putInt(rec.y);
                }
                readBuffer.putInt(rec.dwheel);
                readBuffer.putLong(rec.nanos);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Synthetic keyboard input
    // -------------------------------------------------------------------------

    public static void setKeyDown(int keyCode, boolean down) {
        synchronized (INPUT_LOCK) {
            if (keyCode < 0 || keyCode >= keyDown.length) {
                return;
            }
            byte prev = keyDown[keyCode];
            byte next = (byte) (down ? 1 : 0);
            byte repeat = (down && prev != 0) ? (byte) 1 : (byte) 0;
            keyDown[keyCode] = next;
            keyQueue.addLast(new KeyEventRecord(keyCode, next, 0, System.nanoTime(), repeat));
        }
    }

    public static void pushKeyEvent(int keyCode, char ch, boolean down) {
        synchronized (INPUT_LOCK) {
            int clampedCode = (keyCode >= 0 && keyCode < keyDown.length) ? keyCode : Keyboard.KEY_NONE;
            byte prev = keyDown[clampedCode];
            byte next = (byte) (down ? 1 : 0);
            byte repeat = (down && clampedCode != Keyboard.KEY_NONE && prev != 0) ? (byte) 1 : (byte) 0;
            if (clampedCode != Keyboard.KEY_NONE) {
                keyDown[clampedCode] = next;
            }
            keyQueue.addLast(new KeyEventRecord(clampedCode, next, ch & 0xFFFF, System.nanoTime(), repeat));
        }
    }

    public static void typeString(String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        synchronized (INPUT_LOCK) {
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                int mapped = mapCharToKeyCode(c);
                boolean needsShift = charRequiresShift(c);
                boolean shiftAlreadyDown = keyDown[Keyboard.KEY_LSHIFT] != 0;

                if (needsShift && !shiftAlreadyDown) {
                    keyDown[Keyboard.KEY_LSHIFT] = 1;
                    keyQueue.addLast(new KeyEventRecord(Keyboard.KEY_LSHIFT, (byte) 1, 0, System.nanoTime(), (byte) 0));
                }

                if (mapped != Keyboard.KEY_NONE) {
                    keyDown[mapped] = 1;
                    keyQueue.addLast(new KeyEventRecord(mapped, (byte) 1, c & 0xFFFF, System.nanoTime(), (byte) 0));
                    keyDown[mapped] = 0;
                    keyQueue.addLast(new KeyEventRecord(mapped, (byte) 0, 0, System.nanoTime(), (byte) 0));
                } else {
                    keyQueue.addLast(new KeyEventRecord(Keyboard.KEY_NONE, (byte) 1, c & 0xFFFF, System.nanoTime(), (byte) 0));
                    keyQueue.addLast(new KeyEventRecord(Keyboard.KEY_NONE, (byte) 0, 0, System.nanoTime(), (byte) 0));
                }

                if (needsShift && !shiftAlreadyDown) {
                    keyDown[Keyboard.KEY_LSHIFT] = 0;
                    keyQueue.addLast(new KeyEventRecord(Keyboard.KEY_LSHIFT, (byte) 0, 0, System.nanoTime(), (byte) 0));
                }
            }
        }
    }

    public static void clearInputs() {
        synchronized (INPUT_LOCK) {
            mouseQueue.clear();
            keyQueue.clear();
            for (int i = 0; i < mouseButtons.length; i++) {
                mouseButtons[i] = 0;
            }
            for (int i = 0; i < keyDown.length; i++) {
                keyDown[i] = 0;
            }
            accumDx = 0;
            accumDy = 0;
            accumDwheel = 0;
        }
    }

    static void pollKeyboard(ByteBuffer keyDownBuffer) {
        if (keyDownBuffer == null) {
            return;
        }
        synchronized (INPUT_LOCK) {
            int pos = keyDownBuffer.position();
            int len = Math.min(keyDownBuffer.remaining(), keyDown.length);
            keyDownBuffer.put(keyDown, 0, len);
            keyDownBuffer.position(pos);
        }
    }

    static void readKeyboard(ByteBuffer readBuffer) {
        if (readBuffer == null) {
            return;
        }
        synchronized (INPUT_LOCK) {
            while (readBuffer.remaining() >= KEY_EVENT_SIZE && !keyQueue.isEmpty()) {
                KeyEventRecord rec = keyQueue.removeFirst();
                readBuffer.putInt(rec.keyCode);
                readBuffer.put(rec.state);
                readBuffer.putInt(rec.character);
                readBuffer.putLong(rec.nanos);
                readBuffer.put(rec.repeat);
            }
        }
    }

    private static boolean charRequiresShift(char c) {
        if (c >= 'A' && c <= 'Z') {
            return true;
        }
        switch (c) {
            case '!':
            case '@':
            case '#':
            case '$':
            case '%':
            case '^':
            case '&':
            case '*':
            case '(':
            case ')':
            case '_':
            case '+':
            case '{':
            case '}':
            case '|':
            case ':':
            case '"':
            case '<':
            case '>':
            case '?':
            case '~':
                return true;
            default:
                return false;
        }
    }

    private static int mapCharToKeyCode(char c) {
        char lower = (c >= 'A' && c <= 'Z') ? (char) (c + ('a' - 'A')) : c;
        switch (lower) {
            case 'a': return Keyboard.KEY_A;
            case 'b': return Keyboard.KEY_B;
            case 'c': return Keyboard.KEY_C;
            case 'd': return Keyboard.KEY_D;
            case 'e': return Keyboard.KEY_E;
            case 'f': return Keyboard.KEY_F;
            case 'g': return Keyboard.KEY_G;
            case 'h': return Keyboard.KEY_H;
            case 'i': return Keyboard.KEY_I;
            case 'j': return Keyboard.KEY_J;
            case 'k': return Keyboard.KEY_K;
            case 'l': return Keyboard.KEY_L;
            case 'm': return Keyboard.KEY_M;
            case 'n': return Keyboard.KEY_N;
            case 'o': return Keyboard.KEY_O;
            case 'p': return Keyboard.KEY_P;
            case 'q': return Keyboard.KEY_Q;
            case 'r': return Keyboard.KEY_R;
            case 's': return Keyboard.KEY_S;
            case 't': return Keyboard.KEY_T;
            case 'u': return Keyboard.KEY_U;
            case 'v': return Keyboard.KEY_V;
            case 'w': return Keyboard.KEY_W;
            case 'x': return Keyboard.KEY_X;
            case 'y': return Keyboard.KEY_Y;
            case 'z': return Keyboard.KEY_Z;
            case '1':
            case '!': return Keyboard.KEY_1;
            case '2':
            case '@': return Keyboard.KEY_2;
            case '3':
            case '#': return Keyboard.KEY_3;
            case '4':
            case '$': return Keyboard.KEY_4;
            case '5':
            case '%': return Keyboard.KEY_5;
            case '6':
            case '^': return Keyboard.KEY_6;
            case '7':
            case '&': return Keyboard.KEY_7;
            case '8':
            case '*': return Keyboard.KEY_8;
            case '9':
            case '(': return Keyboard.KEY_9;
            case '0':
            case ')': return Keyboard.KEY_0;
            case '-':
            case '_': return Keyboard.KEY_MINUS;
            case '=':
            case '+': return Keyboard.KEY_EQUALS;
            case '[':
            case '{': return Keyboard.KEY_LBRACKET;
            case ']':
            case '}': return Keyboard.KEY_RBRACKET;
            case '\\':
            case '|': return Keyboard.KEY_BACKSLASH;
            case ';':
            case ':': return Keyboard.KEY_SEMICOLON;
            case '\'':
            case '"': return Keyboard.KEY_APOSTROPHE;
            case '`':
            case '~': return Keyboard.KEY_GRAVE;
            case ',':
            case '<': return Keyboard.KEY_COMMA;
            case '.':
            case '>': return Keyboard.KEY_PERIOD;
            case '/':
            case '?': return Keyboard.KEY_SLASH;
            case ' ': return Keyboard.KEY_SPACE;
            case '\n':
            case '\r': return Keyboard.KEY_RETURN;
            case '\t': return Keyboard.KEY_TAB;
            case '\b': return Keyboard.KEY_BACK;
            default: return Keyboard.KEY_NONE;
        }
    }
}
