package com.ntmcursed.test;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ScreenShotHelper;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * GL-thread screenshot capture via Minecraft's {@link ScreenShotHelper} plus headless image verification:
 * checks non-empty dimensions, non-black/non-solid luminance variance, missing-texture magenta-black checkerboard
 * detection, pixel checksums, and visual diff comparisons.
 */
public final class ScreenshotVerifier {

	public static final double DEFAULT_MIN_VARIANCE = 12.0D;
	public static final double DEFAULT_MIN_NON_BLACK_FRACTION = 0.02D;

	public static final class VerificationResult {
		public final File file;
		public final int width;
		public final int height;
		public final double luminanceVariance;
		public final double nonBlackFraction;
		public final int magentaCount;
		public final int magentaBlackPairs;
		public final String checksum;

		public VerificationResult(File file, int width, int height, double luminanceVariance,
				double nonBlackFraction, int magentaCount, int magentaBlackPairs, String checksum) {
			this.file = file;
			this.width = width;
			this.height = height;
			this.luminanceVariance = luminanceVariance;
			this.nonBlackFraction = nonBlackFraction;
			this.magentaCount = magentaCount;
			this.magentaBlackPairs = magentaBlackPairs;
			this.checksum = checksum;
		}
	}

	public static final class DiffResult {
		public final double meanRgbDiff;
		public final double changedPixelFraction;
		public final int changedPixels;
		public final int totalPixels;

		public DiffResult(double meanRgbDiff, double changedPixelFraction, int changedPixels, int totalPixels) {
			this.meanRgbDiff = meanRgbDiff;
			this.changedPixelFraction = changedPixelFraction;
			this.changedPixels = changedPixels;
			this.totalPixels = totalPixels;
		}
	}

	private ScreenshotVerifier() {
	}

	@SideOnly(Side.CLIENT)
	public static File captureOnClientThread(File runBaseDir, String name) {
		if (runBaseDir == null) {
			throw new IllegalArgumentException("runBaseDir must not be null");
		}
		String safeName = sanitizeName(name);
		String fileName = safeName.endsWith(".png") ? safeName : (safeName + ".png");
		File shotsDir = new File(runBaseDir, "screenshots");
		if (!shotsDir.exists() && !shotsDir.mkdirs()) {
			throw new IllegalStateException("Could not create screenshots dir: " + shotsDir);
		}
		File outFile = new File(shotsDir, fileName);
		if (outFile.exists()) {
			outFile.delete();
		}

		Minecraft mc = Minecraft.getMinecraft();
		// Drain pre-existing GL error only after verifying clean render state via explicit checks elsewhere;
		// here capture Screenshot via ScreenShotHelper on GL thread.
		IChatComponent msg = ScreenShotHelper.saveScreenshot(runBaseDir, fileName, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
		int glErr = GL11.glGetError();
		if (glErr != GL11.GL_NO_ERROR) {
			throw new AssertionError("OpenGL error during ScreenShotHelper.saveScreenshot(" + fileName + "): 0x" + Integer.toHexString(glErr));
		}
		if (!outFile.exists() || outFile.length() == 0L) {
			throw new AssertionError("Screenshot file not created: " + outFile + " (" + (msg == null ? "null" : msg.getUnformattedText()) + ")");
		}
		return outFile;
	}

	public static String sanitizeName(String name) {
		if (name == null || name.trim().isEmpty()) {
			return "screenshot";
		}
		return name.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
	}

	public static BufferedImage readImage(File file) {
		try {
			BufferedImage img = ImageIO.read(file);
			if (img == null) {
				throw new AssertionError("ImageIO.read returned null for " + file);
			}
			return img;
		} catch (IOException e) {
			throw new AssertionError("Failed reading screenshot " + file + ": " + e.getMessage(), e);
		}
	}

	public static VerificationResult verify(File file) {
		return verify(file, DEFAULT_MIN_VARIANCE, DEFAULT_MIN_NON_BLACK_FRACTION, true);
	}

	public static VerificationResult verify(File file, double minVariance, double minNonBlackFraction, boolean failOnMissingTexture) {
		BufferedImage img = readImage(file);
		int w = img.getWidth();
		int h = img.getHeight();
		if (w <= 0 || h <= 0) {
			throw new AssertionError("Screenshot has invalid dimensions " + w + "x" + h + ": " + file);
		}

		int[] pixels = img.getRGB(0, 0, w, h, null, 0, w);
		int total = pixels.length;
		double sumLum = 0.0D;
		double sumLumSq = 0.0D;
		int nonBlack = 0;

		boolean[] isMagenta = new boolean[total];
		boolean[] isNearBlack = new boolean[total];
		int magentaCount = 0;

		for (int i = 0; i < total; i++) {
			int rgb = pixels[i];
			int r = (rgb >> 16) & 0xFF;
			int g = (rgb >> 8) & 0xFF;
			int b = rgb & 0xFF;

			double lum = 0.2126D * r + 0.7152D * g + 0.0722D * b;
			sumLum += lum;
			sumLumSq += lum * lum;
			if (r > 12 || g > 12 || b > 12) {
				nonBlack++;
			}

			// Minecraft missing-texture checkerboard is #F800F8 / #FF00FF adjacent to #000000.
			if (r >= 200 && g <= 35 && b >= 200 && Math.abs(r - b) <= 45) {
				isMagenta[i] = true;
				magentaCount++;
			} else if (r <= 25 && g <= 25 && b <= 25) {
				isNearBlack[i] = true;
			}
		}

		double meanLum = sumLum / total;
		double variance = Math.max(0.0D, (sumLumSq / total) - (meanLum * meanLum));
		double nonBlackFraction = nonBlack / (double) total;

		int magentaBlackPairs = 0;
		int firstPairX = -1;
		int firstPairY = -1;
		for (int y = 0; y < h; y++) {
			int row = y * w;
			for (int x = 0; x < w; x++) {
				int idx = row + x;
				if (isMagenta[idx]) {
					boolean adjBlack = (x + 1 < w && isNearBlack[idx + 1])
							|| (x - 1 >= 0 && isNearBlack[idx - 1])
							|| (y + 1 < h && isNearBlack[idx + w])
							|| (y - 1 >= 0 && isNearBlack[idx - w]);
					if (adjBlack) {
						magentaBlackPairs++;
						if (firstPairX == -1) {
							firstPairX = x;
							firstPairY = y;
						}
					}
				}
			}
		}

		String checksum = pixelChecksum(pixels);
		VerificationResult result = new VerificationResult(file, w, h, variance, nonBlackFraction, magentaCount, magentaBlackPairs, checksum);

		if (nonBlackFraction < minNonBlackFraction) {
			throw new AssertionError(String.format(
					"Screenshot %s appears all black (nonBlackFraction=%.4f < %.4f, variance=%.2f)",
					file.getName(), nonBlackFraction, minNonBlackFraction, variance));
		}
		if (variance < minVariance) {
			throw new AssertionError(String.format(
					"Screenshot %s appears uniform/flat (variance=%.2f < %.2f, nonBlackFraction=%.4f)",
					file.getName(), variance, minVariance, nonBlackFraction));
		}
		if (failOnMissingTexture && magentaCount >= 12 && magentaBlackPairs >= 8) {
			throw new AssertionError(String.format(
					"Detected potential missing-texture magenta-black checkerboard in %s (magenta=%d, adjPairs=%d, first=(%d,%d))",
					file.getName(), magentaCount, magentaBlackPairs, firstPairX, firstPairY));
		}

		return result;
	}

	public static String pixelChecksum(BufferedImage img) {
		int w = img.getWidth();
		int h = img.getHeight();
		int[] pixels = img.getRGB(0, 0, w, h, null, 0, w);
		return pixelChecksum(pixels);
	}

	public static String pixelChecksum(int[] pixels) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			ByteBuffer buf = ByteBuffer.allocate(pixels.length * 4).order(ByteOrder.BIG_ENDIAN);
			buf.asIntBuffer().put(pixels);
			md.update(buf.array());
			byte[] digest = md.digest();
			StringBuilder sb = new StringBuilder(digest.length * 2);
			for (byte b : digest) {
				sb.append(Character.forDigit((b >> 4) & 0xF, 16));
				sb.append(Character.forDigit(b & 0xF, 16));
			}
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 unavailable", e);
		}
	}

	public static DiffResult meanDiff(File fileA, File fileB) {
		return meanDiff(readImage(fileA), readImage(fileB));
	}

	public static DiffResult meanDiff(BufferedImage a, BufferedImage b) {
		int w = Math.min(a.getWidth(), b.getWidth());
		int h = Math.min(a.getHeight(), b.getHeight());
		if (w <= 0 || h <= 0) {
			throw new IllegalArgumentException("Cannot diff empty images");
		}
		int[] pa = a.getRGB(0, 0, w, h, null, 0, w);
		int[] pb = b.getRGB(0, 0, w, h, null, 0, w);
		long totalDiff = 0L;
		int changedPixels = 0;
		for (int i = 0; i < pa.length; i++) {
			int rgbA = pa[i];
			int rgbB = pb[i];
			int dr = Math.abs(((rgbA >> 16) & 0xFF) - ((rgbB >> 16) & 0xFF));
			int dg = Math.abs(((rgbA >> 8) & 0xFF) - ((rgbB >> 8) & 0xFF));
			int db = Math.abs((rgbA & 0xFF) - (rgbB & 0xFF));
			int sum = dr + dg + db;
			totalDiff += sum;
			if (sum > 6) {
				changedPixels++;
			}
		}
		double meanChannelDiff = totalDiff / (double) (pa.length * 3L);
		double changedFraction = changedPixels / (double) pa.length;
		return new DiffResult(meanChannelDiff, changedFraction, changedPixels, pa.length);
	}
}
