package com.example.resume.util;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Set;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;

public final class ImageCompressUtil {
   public static final long MAX_BYTES = 153600L;
   public static final int MAX_DIMENSION = 1600;
   private static final int[] DIMENSION_LADDER = new int[]{1600, 1366, 1152, 960};
   private static final float[] QUALITIES = new float[]{0.82F, 0.72F, 0.62F, 0.52F, 0.44F};
   private static final Set<String> COMPRESSIBLE = Set.of(".jpg", ".jpeg", ".png", ".bmp");

   private ImageCompressUtil() {
   }

   public static boolean supports(String extension) {
      return extension != null && COMPRESSIBLE.contains(extension.toLowerCase());
   }

   public static byte[] compressIfNeeded(byte[] raw, String extension) {
      if (!supports(extension)) {
         return null;
      } else {
         BufferedImage src;
         try {
            src = ImageIO.read(new ByteArrayInputStream(raw));
         } catch (IOException var15) {
            return null;
         }

         if (src == null) {
            return null;
         } else if ((long)raw.length <= 153600L && src.getWidth() <= 1600 && src.getHeight() <= 1600) {
            return null;
         } else {
            byte[] best = null;

            for (int maxDim : DIMENSION_LADDER) {
               if (maxDim <= Math.max(src.getWidth(), src.getHeight())) {
                  BufferedImage scaled = scaleTo(src, maxDim);
                  BufferedImage opaque = flattenWhite(scaled);
                  if (opaque != scaled) {
                     scaled.flush();
                  }

                  for (float q : QUALITIES) {
                     byte[] out = writeJpeg(opaque, q);
                     if (out != null) {
                        if (best == null || out.length < best.length) {
                           best = out;
                        }

                        if ((long)out.length <= 153600L) {
                           opaque.flush();
                           src.flush();
                           return out;
                        }
                     }
                  }

                  opaque.flush();
               }
            }

            src.flush();
            return best;
         }
      }
   }

   private static BufferedImage scaleTo(BufferedImage src, int maxDim) {
      int w = src.getWidth();
      int h = src.getHeight();
      int longest = Math.max(w, h);
      if (longest <= maxDim) {
         return src;
      } else {
         double ratio = (double)maxDim / (double)longest;
         int nw = Math.max(1, (int)Math.round((double)w * ratio));
         int nh = Math.max(1, (int)Math.round((double)h * ratio));
         BufferedImage dst = new BufferedImage(nw, nh, 1);
         Graphics2D g = dst.createGraphics();
         g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
         g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
         g.drawImage(src, 0, 0, nw, nh, null);
         g.dispose();
         return dst;
      }
   }

   private static BufferedImage flattenWhite(BufferedImage img) {
      if (!img.getColorModel().hasAlpha() && img.getType() == 1) {
         return img;
      } else {
         BufferedImage rgb = new BufferedImage(img.getWidth(), img.getHeight(), 1);
         Graphics2D g = rgb.createGraphics();
         g.setColor(Color.WHITE);
         g.fillRect(0, 0, img.getWidth(), img.getHeight());
         g.drawImage(img, 0, 0, null);
         g.dispose();
         img.flush();
         return rgb;
      }
   }

   private static byte[] writeJpeg(BufferedImage img, float quality) {
      Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
      if (!writers.hasNext()) {
         return null;
      }
      ImageWriter writer = writers.next();

      try {
         ByteArrayOutputStream bos = new ByteArrayOutputStream();
         try (MemoryCacheImageOutputStream out = new MemoryCacheImageOutputStream(bos)) {
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(2);
            param.setCompressionQuality(quality);
            writer.setOutput(out);
            writer.write(null, new IIOImage(img, null, null), param);
            out.flush();
         }
         return bos.toByteArray();
      }
      catch (IOException e) {
         return null;
      }
      finally {
         writer.dispose();
      }
   }
}
