package com.example.wsdlgenerator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class WsdlController {

    @Autowired
    private WsdlService wsdlService;

    @PostMapping("/generate")
    public ResponseEntity<byte[]> generateClasses(@RequestParam("wsdl") MultipartFile file) {
        try {
            byte[] zipBytes = wsdlService.generateJavaClasses(file);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "generated-classes.zip");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(zipBytes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}