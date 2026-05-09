package com.samwel.srlis.actor.utils;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Component
public class FileUtility {

    /**
     * Extracts files into a Map of safely cached MultipartFiles.
     */
    public Map<String, MultipartFile> extractFileDetails(MultipartFile contractFile, MultipartFile affidavitFile) throws IOException {
        Map<String, MultipartFile> files = new HashMap<>();

        if (contractFile != null && !contractFile.isEmpty()) {
            files.put("projectContractFile", new InMemoryMultipartFile("projectContractFile", contractFile));
        }

        if (affidavitFile != null && !affidavitFile.isEmpty()) {
            files.put("projectAffidavitFile", new InMemoryMultipartFile("projectAffidavitFile", affidavitFile));
        }

        return files;
    }

    /**
     * An in-memory implementation of Spring's MultipartFile.
     * This reads the bytes immediately so the file data survives after the HTTP request closes.
     */
    public static class InMemoryMultipartFile implements MultipartFile {
        private final String name;
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        public InMemoryMultipartFile(String name, MultipartFile originalFile) throws IOException {
            this.name = name;
            this.originalFilename = originalFile.getOriginalFilename();
            this.contentType = originalFile.getContentType();
            this.content = originalFile.getBytes(); // Read and store the file bytes safely
        }

        @Override public String getName() { return name; }
        @Override public String getOriginalFilename() { return originalFilename; }
        @Override public String getContentType() { return contentType; }
        @Override public boolean isEmpty() { return content == null || content.length == 0; }
        @Override public long getSize() { return content.length; }
        @Override public byte[] getBytes() { return content; }
        @Override public InputStream getInputStream() { return new ByteArrayInputStream(content); }

        @Override
        public void transferTo(File dest) throws IOException {
            try (FileOutputStream fos = new FileOutputStream(dest)) {
                fos.write(content);
            }
        }
    }
}