package com.deeplove.neighborhelp.fileService.service;

import com.deeplove.neighborhelp.fileService.config.CosConfig;

import com.deeplove.neighborhelp.fileService.utils.FileUploadHelper;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.http.HttpMethodName;
import com.qcloud.cos.model.*;
import com.ruoyi.common.core.utils.uuid.UUID;
import jakarta.annotation.PreDestroy;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.io.output.ByteArrayOutputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class CosService {

    @Autowired
    private CosConfig cosConfig;

    private final COSClient cosClient;
    //private final Client tmsClient; // 腾讯云内容安全客户端

    @Autowired
    public CosService(CosConfig cosConfig) {
        // 初始化COS客户端
        this.cosClient = cosConfig.cosClient();

        // 初始化腾讯云内容安全客户端
        // Credential cred = new Credential(cosConfig.getSecretId(), cosConfig.getSecretKey());
        //this.tmsClient = new Client(cred, cosConfig.getTmsRegion());
    }

    /**
     * 上传用户照片(带压缩和安全检测)
     */
    @Transactional
    public String uploadPhoto(MultipartFile file,String phone) {
        // 生成唯一文件名
        String fileName = getNewFileName(file);
        String filePath = phone + "/" + fileName;
        // 压缩图片
        try (InputStream inputStream = compressImage(file)) {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType("image/jpeg");
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    cosConfig.getBucketName(),
                    filePath,
                    inputStream,
                    metadata
            );
            cosClient.putObject(putObjectRequest);
        } catch (Exception e) {
            //图片过大，上传失败
            return null;
        }

        // 安全检测
        boolean isSafe = checkImageSafety(fileName,phone);
        if (!isSafe) {
            deletePhoto(fileName, phone);
            return null;
        }
        return fileName;
    }

    /**
     * 获取照片URL(7天有效期)
     */
    public String getPhotoUrl(String fileName, String phone) {

        // todo 默认头像处理?

        // 获取存储路径
        String filePath = phone+ "/" + fileName;

        // 生成预签名URL
        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(
                cosConfig.getBucketName(),
                filePath,
                HttpMethodName.GET);

        // 设置7天过期时间
        request.setExpiration(new Date(System.currentTimeMillis() + TimeUnit.DAYS.toMillis(7)));

        // 添加图片处理参数(转换为webp)
        request.addRequestParameter("imageMogr2/format/webp", null);
        URL url = cosClient.generatePresignedUrl(request);
        return url.toString();
    }

    /**
     * 删除指定照片
     */
    @Transactional
    public boolean deletePhoto(String fileName,String phone) {
        String filePath = phone + "/" + fileName;
        try {
            cosClient.deleteObject(cosConfig.getBucketName(), filePath);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    /**
     * 删除整个用户文件夹(按手机号)
     */
    @Transactional
    public boolean deleteUserFolder(String telephone) {
        String folderPath = telephone + "/";

        try {
            // 列出文件夹下所有对象
            ListObjectsRequest listObjectsRequest = new ListObjectsRequest();
            listObjectsRequest.setBucketName(cosConfig.getBucketName());
            listObjectsRequest.setPrefix(folderPath);

            ObjectListing objectListing = cosClient.listObjects(listObjectsRequest);

            // 批量删除
            for (COSObjectSummary objectSummary : objectListing.getObjectSummaries()) {
                cosClient.deleteObject(cosConfig.getBucketName(), objectSummary.getKey());
            }
        } catch (Exception e) {
           return false;
        }
        return true;
    }

    /**
     * 图片压缩处理
     */
    private InputStream compressImage(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();

        // 检查文件后缀
        if (originalFilename != null && originalFilename.endsWith(".JPG")) {
            String newFilename = originalFilename.substring(0, originalFilename.lastIndexOf('.')) + ".jpg";
            file = FileUploadHelper.changeFileExtension(file, newFilename);
        }

        double quality = 1.0;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        BufferedImage image = ImageIO.read(file.getInputStream());
        if ("image/png".equals(file.getContentType()) || "image/bmp".equals(file.getContentType())) {
            // 转换PNG/BMP为JPG
            BufferedImage convertedImg = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = convertedImg.createGraphics();
            g2d.drawImage(image, 0, 0, Color.WHITE, null);
            g2d.dispose();
            ImageIO.write(convertedImg, "jpg", outputStream);
        } else {
            Thumbnails.of(image)
                    .size(720, 1280)
                    .outputFormat("jpg")
                    .outputQuality(quality)
                    .toOutputStream(outputStream);
        }

        // 渐进式压缩直到小于1MB
        while (outputStream.size() > 1024 * 1024 && quality > 0) {
            outputStream.reset();
            quality -= 0.1;
            Thumbnails.of(image)
                    .size(720, 1280)
                    .outputQuality(quality)
                    .toOutputStream(outputStream);
        }

        if (quality == 0) {
            //图片过大
            return null;
        }

        return new ByteArrayInputStream(outputStream.toByteArray());
    }

    /**
     * 腾讯云内容安全检测
     */
    private boolean checkImageSafety(String fileName, String phone)  {
//        String tempUrl = getPhotoUrl(fileName, phone);
//
//        // 构造内容安全检测请求
//        ImageModerationRequest req = new ImageModerationRequest();
//        req.setFileUrl(tempUrl);
//        req.setDataId(UUID.randomUUID().toString());
//        req.setBizType(cosConfig.getTmsBizType()); // 业务类型
//
//        try {
//            ImageModerationResponse resp = tmsClient.ImageModeration(req);
//            if (resp.getSuggestion().equals("Pass")) {
//                return true;
//            } else {
//                // 检测不通过发送系统消息
//                messageService.insertSystemMessage(
//                        userId,
//                        "照片内容违规已被删除",
//                        SYSTEM_MESSAGE_IMAGE_URL);
//                return false;
//            }
//        } catch (TencentCloudSDKException e) {
//            return false;
//        }
        return true;
    }

    private String getNewFileName(MultipartFile file) {
        String originalFileName = file.getOriginalFilename();
        String fileExtension = "";

        if (originalFileName != null && originalFileName.contains(".")) {
            fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }

        return UUID.randomUUID().toString() + fileExtension;
    }

    @PreDestroy
    public void shutdown() {
        if (cosClient != null) {
            cosClient.shutdown();
        }
    }
}