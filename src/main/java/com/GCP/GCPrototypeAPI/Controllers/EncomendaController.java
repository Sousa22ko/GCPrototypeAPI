package com.GCP.GCPrototypeAPI.Controllers;

import com.GCP.GCPrototypeAPI.Domains.ImagePathDTO;
import com.GCP.GCPrototypeAPI.Utils.ImagePreProcess;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Paths;

@RestController
@RequestMapping("/encomenda")
public class EncomendaController {

    private final ITesseract iTesseract;

    public EncomendaController() {
        iTesseract = new Tesseract();
        iTesseract.setDatapath(Paths.get("").toAbsolutePath().resolve("src/tessdata").toString());
        iTesseract.setLanguage("por");
        iTesseract.setVariable("user_defined_dpi", "300");
    }

    @PostMapping
    public String processar(@RequestBody ImagePathDTO body) {
        File file = new File(body.imagemPath);
        try {
            BufferedImage image = ImageIO.read(file);
            return iTesseract.doOCR(ImagePreProcess.preprocess(image, true));
//            return iTesseract.doOCR(image);
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}
