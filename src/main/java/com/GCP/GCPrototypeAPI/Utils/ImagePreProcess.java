package com.GCP.GCPrototypeAPI.Utils;


import boofcv.abst.distort.FDistort;
import boofcv.alg.enhance.EnhanceImageOps;
import boofcv.alg.filter.binary.BinaryImageOps;
import boofcv.alg.filter.binary.GThresholdImageOps;

import boofcv.alg.filter.blur.BlurImageOps;
import boofcv.alg.misc.PixelMath;
import boofcv.core.image.ConvertImage;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.struct.ConfigLength;
import boofcv.struct.image.GrayF32;
import boofcv.struct.image.GrayU8;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
public class ImagePreProcess {

    public static BufferedImage preprocess(BufferedImage bi, boolean greyDebug) throws IOException {

        // 1) Converter para escala de cinza
        GrayU8 gray = ConvertBufferedImage.convertFromSingle(bi, null, GrayU8.class);

        // 2) Denoise simples (Gaussian leve)
        GrayU8 denoised = gray.createSameShape();
        BlurImageOps.gaussian(gray, denoised, -1, 1, null);

        // até CLAHE igual
        GrayU8 clahe = denoised.createSameShape();
        EnhanceImageOps.equalizeLocal(denoised, 50, clahe, 256, null);

// blur leve
        GrayU8 blurred = clahe.createSameShape();
        BlurImageOps.gaussian(clahe, blurred, -1, 1, null);

// resize 2x
        GrayU8 resized = new GrayU8(blurred.width * 2, blurred.height * 2);
        new FDistort(blurred, resized).scaleExt().apply();

// unsharp
        GrayF32 resizedF32 = new GrayF32(resized.width, resized.height);
        ConvertImage.convert(resized, resizedF32);

        GrayF32 gauss = resizedF32.createSameShape();
        BlurImageOps.gaussian(resizedF32, gauss, -1, 3, null);

        GrayF32 tmpA = resizedF32.createSameShape();
        GrayF32 tmpB = resizedF32.createSameShape();
        GrayF32 sharpF32 = resizedF32.createSameShape();

        PixelMath.multiply(resizedF32, 1.4f, tmpA);
        PixelMath.multiply(gauss, -0.4f, tmpB);
        PixelMath.add(tmpA, tmpB, sharpF32);
        PixelMath.boundImage(sharpF32, 0f, 255f);

// volta pra U8
        GrayU8 sharpened = new GrayU8(resized.width, resized.height);
        ConvertImage.convert(sharpF32, sharpened);

// opcional: agora sim Otsu e morfologia
        GrayU8 binary = new GrayU8(sharpened.width, sharpened.height);
        double otsu = GThresholdImageOps.computeOtsu(sharpened, 0, 255);
        GThresholdImageOps.threshold(sharpened, binary, otsu, true);

// opcional: abrir/dilatar
        binary = BinaryImageOps.erode8(binary, 1, null);
        binary = BinaryImageOps.dilate8(binary, 1, null);

        // Debug
        if (greyDebug) {
            ImageIO.write(ConvertBufferedImage.convertTo(gray, null), "png", new File("D:/Downloads/1_gray.png"));
            ImageIO.write(ConvertBufferedImage.convertTo(denoised, null), "png", new File("D:/Downloads/2_denoise.png"));
            ImageIO.write(ConvertBufferedImage.convertTo(clahe, null), "png", new File("D:/Downloads/3_clahe.png"));
            ImageIO.write(ConvertBufferedImage.convertTo(blurred, null), "png", new File("D:/Downloads/4_blur.png"));
            ImageIO.write(ConvertBufferedImage.convertTo(binary, null), "png", new File("D:/Downloads/5_thresh.png"));
            //ImageIO.write(ConvertBufferedImage.convertTo(opened, null), "png", new File("D:/Downloads/6_morph.png"));
            ImageIO.write(ConvertBufferedImage.convertTo(resized, null), "png", new File("D:/Downloads/7_resized.png"));
            ImageIO.write(ConvertBufferedImage.convertTo(sharpened, null), "png", new File("D:/Downloads/8_sharpen.png"));
        }

        return ConvertBufferedImage.convertTo(sharpened, null);
    }
}
