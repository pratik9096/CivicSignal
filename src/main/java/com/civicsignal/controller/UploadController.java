package com.civicsignal.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/uploads")
public class UploadController {
    private final Path uploadDir;
    public UploadController(@Value("${app.upload-dir:uploads}") String uploadDir){this.uploadDir=Path.of(uploadDir).toAbsolutePath().normalize();}
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if(file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose an image first.");
        String type=file.getContentType()==null?"":file.getContentType().toLowerCase();
        String ext=switch(type){case "image/jpeg"->".jpg";case "image/png"->".png";case "image/webp"->".webp";case "image/gif"->".gif";default->throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Upload a JPG, PNG, WEBP, or GIF image.");};
        if(file.getSize()>5L*1024*1024) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"Images must be 5 MB or smaller.");
        Files.createDirectories(uploadDir);
        String name=UUID.randomUUID()+ext;
        Files.copy(file.getInputStream(),uploadDir.resolve(name),StandardCopyOption.REPLACE_EXISTING);
        return Map.of("url","/uploads/"+name);
    }
}
