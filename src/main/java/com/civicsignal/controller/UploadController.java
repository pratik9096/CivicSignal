package com.civicsignal.controller;

import java.io.IOException;
import java.util.*;
import java.security.Principal;
import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class UploadController {
    private final JdbcTemplate db;
    public UploadController(JdbcTemplate db){this.db=db;}

    @PostConstruct void setup(){
        db.execute("create table if not exists civic_images (id varchar(36) primary key, owner_email varchar(190) not null, mime varchar(32) not null, content bytea not null, created_at timestamp default current_timestamp)");
    }

    @PostMapping("/api/uploads")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,String> upload(@RequestParam("file") MultipartFile file, Principal principal) throws IOException {
        if(file.isEmpty() || file.getSize()>5L*1024*1024)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose an image up to 5 MB.");
        byte[] bytes=file.getBytes();
        String signature=HexFormat.of().formatHex(bytes,0,Math.min(12,bytes.length));
        String mime;
        if(signature.startsWith("ffd8ff")) mime="image/jpeg";
        else if(signature.startsWith("89504e470d0a1a0a")) mime="image/png";
        else if(signature.startsWith("52494646") && signature.endsWith("57454250")) mime="image/webp";
        else if(signature.startsWith("474946383961") || signature.startsWith("474946383761")) mime="image/gif";
        else throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid image");
        String id=UUID.randomUUID().toString();
        String owner=principal.getName();
        Long used=db.queryForObject("select coalesce(sum(octet_length(content)),0) from civic_images where owner_email=?",Long.class,owner);
        if(used+bytes.length>25L*1024*1024) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"Photo quota reached");
        db.update("insert into civic_images(id,owner_email,mime,content) values(?,?,?,?)",id,owner,mime,bytes);
        return Map.of("url","/uploads/"+id);
    }

    @GetMapping("/uploads/{id}")
    public ResponseEntity<byte[]> image(@PathVariable UUID id, Principal principal){
        String path="/uploads/"+id;
        String sql="select mime,content from civic_images where id=? and (owner_email=? or exists (select 1 from issues where image_url=?))";
        return db.query(sql,(rs,n)->ResponseEntity.ok().contentType(MediaType.parseMediaType(rs.getString(1)))
            .cacheControl(CacheControl.noStore()).body(rs.getBytes(2)),id.toString(),principal==null?"":principal.getName(),path)
            .stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}