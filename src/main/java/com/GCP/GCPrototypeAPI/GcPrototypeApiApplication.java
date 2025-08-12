package com.GCP.GCPrototypeAPI;

import boofcv.alg.filter.binary.GThresholdImageOps;
import boofcv.alg.filter.blur.GBlurImageOps;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.gui.binary.VisualizeBinaryData;
import boofcv.struct.ConfigLength;
import boofcv.struct.image.GrayF32;
import boofcv.struct.image.GrayU8;
import com.GCP.GCPrototypeAPI.Utils.ImagePreProcess;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

@SpringBootApplication
public class GcPrototypeApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(GcPrototypeApiApplication.class, args);
        image();
    }

    public static void image() {
        File file = new File("D:/Downloads/teste2.jpg");

        try {
            BufferedImage antes = ImageIO.read(file);
            ImageIO.write(antes, "png", new File("D:/Downloads/antes2.png"));
            ImageIO.write(ImagePreProcess.preprocess(antes, true), "png", new File("D:/Downloads/depois2.png"));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

}
