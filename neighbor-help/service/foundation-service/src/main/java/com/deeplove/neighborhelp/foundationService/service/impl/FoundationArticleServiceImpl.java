package com.deeplove.neighborhelp.foundationService.service.impl;

import com.deeplove.community.common.core.constant.CosPrefixConstant;
import com.deeplove.neighborhelp.fileService.infrastructure.feignClient.IFileClient;
import com.deeplove.neighborhelp.foundationService.domain.dto.InsertFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.UpdateFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.entity.FoundationArticle;
import com.deeplove.neighborhelp.foundationService.mapper.FoundationArticleMapper;
import com.deeplove.neighborhelp.foundationService.service.FoundationArticleService;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 爱心基金文章表 Service 实现
 */
@Service
public class FoundationArticleServiceImpl implements FoundationArticleService {

    @Autowired
    FoundationArticleMapper foundationArticleMapper;

    @Autowired
    IFileClient remoteFileService;

    /**
     * 新建爱心基金公告
     * @param insertFoundationArticleDTO
     * @return
     */
    @Override
    public boolean insertFoundationArticle(InsertFoundationArticleDTO insertFoundationArticleDTO) {
        FoundationArticle foundationArticle=FoundationArticle.builder()
                .id(IdUtils.snowflakeId())
                .title(insertFoundationArticleDTO.getTitle())
                .content(insertFoundationArticleDTO.getContent())
                .build();
        //将照片存入云端
        if(insertFoundationArticleDTO.getImgUrl1()!=null&&!insertFoundationArticleDTO.getImgUrl1().isEmpty()){
            String imageUrl1=remoteFileService.uploadFile(insertFoundationArticleDTO.getImgUrl1(), CosPrefixConstant.ARTICLE_IMAGE).getData();
            if(imageUrl1==null||imageUrl1.isEmpty()){
                return false;
            }
            foundationArticle.setImgUrl1(imageUrl1);
        }
        if(insertFoundationArticleDTO.getImgUrl2()!=null&&!insertFoundationArticleDTO.getImgUrl2().isEmpty()){
            String imageUrl2=remoteFileService.uploadFile(insertFoundationArticleDTO.getImgUrl2(), CosPrefixConstant.ARTICLE_IMAGE).getData();
            if(imageUrl2==null||imageUrl2.isEmpty()){
                return false;
            }
            foundationArticle.setImgUrl2(imageUrl2);
        }
        if(insertFoundationArticleDTO.getImgUrl3()!=null&&!insertFoundationArticleDTO.getImgUrl3().isEmpty()){
            String imageUrl3=remoteFileService.uploadFile(insertFoundationArticleDTO.getImgUrl3(), CosPrefixConstant.ARTICLE_IMAGE).getData();
            if(imageUrl3==null||imageUrl3.isEmpty()){
                return false;
            }
            foundationArticle.setImgUrl3(imageUrl3);
        }
        foundationArticleMapper.insert(foundationArticle);
        return true;
    }

    /**
     * 更新爱心基金公告（不包括图片）
     * @param updateFoundationArticleDTO
     * @return
     */
    @Override
    public boolean updateFoundationArticle(UpdateFoundationArticleDTO updateFoundationArticleDTO) {
        FoundationArticle foundationArticle=FoundationArticle.builder()
                 .id(updateFoundationArticleDTO.getId())
                .title(updateFoundationArticleDTO.getTitle())
                .content(updateFoundationArticleDTO.getContent())
                .viewCount(updateFoundationArticleDTO.getViewCount())
                .build();
        foundationArticleMapper.updateById(foundationArticle);
        return foundationArticleMapper.updateById(foundationArticle)>0;
    }
    @Transactional
    @Override
    public boolean deleteFoundationArticle(Long articleId) {
        FoundationArticle foundationArticle=foundationArticleMapper.selectById(articleId);
        boolean flag=true;
        //将云端照片删除
        if(foundationArticle.getImgUrl1()!=null&&!foundationArticle.getImgUrl1().isEmpty()){
            remoteFileService.deleteFile(foundationArticle.getImgUrl1(), CosPrefixConstant.ARTICLE_IMAGE);
        }
        if(foundationArticle.getImgUrl2()!=null&&!foundationArticle.getImgUrl2().isEmpty()){
            remoteFileService.deleteFile(foundationArticle.getImgUrl2(), CosPrefixConstant.ARTICLE_IMAGE);
        }
        if(foundationArticle.getImgUrl3()!=null&&!foundationArticle.getImgUrl3().isEmpty()){
            remoteFileService.deleteFile(foundationArticle.getImgUrl3(), CosPrefixConstant.ARTICLE_IMAGE);
        }
        if(foundationArticleMapper.deleteById(articleId)<=0);{
            flag=false;
        }
        return flag;
    }

    // 基础的 CRUD 操作已通过父类实现
    // 可以在此添加业务特有的方法实现
}