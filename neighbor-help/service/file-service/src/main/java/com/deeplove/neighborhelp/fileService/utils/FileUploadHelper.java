package com.deeplove.neighborhelp.fileService.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 修改文件名后缀
 */
public class FileUploadHelper {

    /**
     * 修改文件后缀
     * @param originalFile
     * @param newExtension
     * @return
     * @throws IOException
     */
    public static MultipartFile changeFileExtension(MultipartFile originalFile, String newExtension) throws IOException {
        // 读取原始文件内容
        byte[] content = originalFile.getBytes();
        String originalFilename = originalFile.getOriginalFilename();

        // 检查文件名是否有效
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new IllegalArgumentException("Original filename does not have an extension");
        }

        String newFilename = originalFilename.substring(0, originalFilename.lastIndexOf('.')) + "." + newExtension;

        // 创建临时文件
        Path tempFile = Files.createTempFile(UniqueOrderNumberGenerator.generateOrderNumber(1L), "." + newExtension);
        try {
            Files.write(tempFile, content);

            // 使用临时文件创建新的 MultipartFile
            return new MockMultipartFile("file",
                    newFilename, originalFile.getContentType(), Files.readAllBytes(tempFile));
        } finally {
            // 删除临时文件
            Files.deleteIfExists(tempFile);
        }
    }

    // MockMultipartFile 是一个用于测试的 MultipartFile 实现
    public static class MockMultipartFile implements MultipartFile {
        private String name;
        private String originalFilename;
        private String contentType;
        private byte[] content;

        public MockMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return content == null || content.length == 0;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        public byte[] getBytes() throws IOException {
            return content;
        }

        @Override
        public InputStream getInputStream() throws IOException {
            return new ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(File dest) throws IOException, IllegalStateException {
            Files.copy(new ByteArrayInputStream(content), dest.toPath());
        }
    }
}
