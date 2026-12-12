package com.ntmcursed.test.headless;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * LaunchWrapper {@link IClassTransformer} for windowless macOS OpenGL testing:
 * <ol>
 *   <li>Redirects {@code OpenGlHelper.func_153171_g(int target, int framebuffer)} when
 *       {@code framebuffer == 0} to {@code HeadlessBridge.ensureAndGetDefaultFbo()}, because
 *       windowless macOS contexts have {@code GL_FRAMEBUFFER_UNDEFINED} on FBO 0.</li>
 *   <li>Hooks {@code Minecraft.checkGLError(String)} inside its non-zero error branch to record
 *       the OpenGL error into {@link HeadlessTestErrors#recordGlError(String, int)} without
 *       altering vanilla logging or error consumption.</li>
 * </ol>
 */
public final class HeadlessClientClassTransformer implements IClassTransformer {

    private static final String OPENGL_HELPER_CLASS = "net.minecraft.client.renderer.OpenGlHelper";
    private static final String MINECRAFT_CLASS = "net.minecraft.client.Minecraft";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) {
            return null;
        }
        if (OPENGL_HELPER_CLASS.equals(transformedName) || OPENGL_HELPER_CLASS.equals(name)) {
            return transformOpenGlHelper(name, basicClass);
        }
        if (MINECRAFT_CLASS.equals(transformedName) || MINECRAFT_CLASS.equals(name)) {
            return transformMinecraft(name, basicClass);
        }
        return basicClass;
    }

    private static byte[] transformOpenGlHelper(final String rawName, byte[] basicClass) {
        ClassReader cr = new ClassReader(basicClass);
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        final boolean isDeobf = OPENGL_HELPER_CLASS.equals(rawName);
        final boolean[] modified = new boolean[1];

        ClassVisitor cv = new ClassVisitor(Opcodes.ASM5, cw) {
            private boolean hasStackMapFrames = true;

            @Override
            public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
                this.hasStackMapFrames = (version & 0xFFFF) >= Opcodes.V1_6;
                super.visit(version, access, name, signature, superName, interfaces);
            }

            @Override
            public MethodVisitor visitMethod(int access, String methodName, String desc, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, methodName, desc, signature, exceptions);
                boolean isTarget = "(II)V".equals(desc) && ("func_153171_g".equals(methodName)
                        || "glBindFramebuffer".equals(methodName)
                        || (!isDeobf && "g".equals(methodName)));
                if (!isTarget || mv == null) {
                    return mv;
                }
                modified[0] = true;
                final boolean emitFrame = this.hasStackMapFrames;
                return new MethodVisitor(Opcodes.ASM5, mv) {
                    @Override
                    public void visitCode() {
                        super.visitCode();
                        Label skip = new Label();
                        mv.visitVarInsn(Opcodes.ILOAD, 1);
                        mv.visitJumpInsn(Opcodes.IFNE, skip);
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC,
                                "org/lwjgl/opengl/HeadlessBridge",
                                "ensureAndGetDefaultFbo",
                                "()I",
                                false);
                        mv.visitVarInsn(Opcodes.ISTORE, 1);
                        mv.visitLabel(skip);
                        if (emitFrame) {
                            mv.visitFrame(Opcodes.F_SAME, 0, null, 0, null);
                        }
                    }
                };
            }
        };

        cr.accept(cv, 0);
        return modified[0] ? cw.toByteArray() : basicClass;
    }

    private static byte[] transformMinecraft(final String rawName, byte[] basicClass) {
        ClassReader cr = new ClassReader(basicClass);
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        final boolean isDeobf = MINECRAFT_CLASS.equals(rawName);
        final boolean[] modified = new boolean[1];

        ClassVisitor cv = new ClassVisitor(Opcodes.ASM5, cw) {
            @Override
            public MethodVisitor visitMethod(int access, String methodName, String desc, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, methodName, desc, signature, exceptions);
                boolean isTarget = "(Ljava/lang/String;)V".equals(desc) && ("checkGLError".equals(methodName)
                        || "func_71361_d".equals(methodName)
                        || (!isDeobf && "b".equals(methodName)));
                if (!isTarget || mv == null) {
                    return mv;
                }
                return new MethodVisitor(Opcodes.ASM5, mv) {
                    private boolean sawGetError = false;
                    private int errVar = -1;
                    private boolean injected = false;

                    @Override
                    public void visitMethodInsn(int opcode, String owner, String mName, String mDesc, boolean itf) {
                        super.visitMethodInsn(opcode, owner, mName, mDesc, itf);
                        if (!this.injected
                                && opcode == Opcodes.INVOKESTATIC
                                && "org/lwjgl/opengl/GL11".equals(owner)
                                && "glGetError".equals(mName)
                                && "()I".equals(mDesc)) {
                            this.sawGetError = true;
                        }
                    }

                    @Override
                    public void visitVarInsn(int opcode, int var) {
                        super.visitVarInsn(opcode, var);
                        if (this.sawGetError && !this.injected && this.errVar < 0 && opcode == Opcodes.ISTORE) {
                            this.errVar = var;
                        }
                    }

                    @Override
                    public void visitJumpInsn(int opcode, Label label) {
                        super.visitJumpInsn(opcode, label);
                        if (this.sawGetError && !this.injected && this.errVar >= 0 && opcode == Opcodes.IFEQ) {
                            this.injected = true;
                            modified[0] = true;
                            mv.visitVarInsn(Opcodes.ALOAD, 1);
                            mv.visitVarInsn(Opcodes.ILOAD, this.errVar);
                            mv.visitMethodInsn(Opcodes.INVOKESTATIC,
                                    "com/ntmcursed/test/headless/HeadlessTestErrors",
                                    "recordGlError",
                                    "(Ljava/lang/String;I)V",
                                    false);
                        }
                    }
                };
            }
        };

        cr.accept(cv, 0);
        return modified[0] ? cw.toByteArray() : basicClass;
    }
}
