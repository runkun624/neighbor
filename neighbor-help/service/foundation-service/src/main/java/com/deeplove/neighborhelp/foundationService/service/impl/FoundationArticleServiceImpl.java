package com.deeplove.neighborhelp.foundationService.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.community.common.core.constant.CosPrefixConstant;
import com.deeplove.neighborhelp.fileService.infrastructure.feignClient.IFileClient;
import com.deeplove.neighborhelp.foundationService.domain.dto.InsertFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.SearchFoundationPageDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.UpdateFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.entity.FoundationArticle;
import com.deeplove.neighborhelp.foundationService.domain.vo.SearchFoundationPageVO;
import com.deeplove.neighborhelp.foundationService.mapper.FoundationArticleMapper;
import com.deeplove.neighborhelp.foundationService.service.FoundationArticleService;
import com.github.pagehelper.util.StringUtil;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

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
            if(StringUtil.isEmpty(imageUrl1)){
                return false;
            }
            foundationArticle.setImgUrl1(imageUrl1);
        }
        if(insertFoundationArticleDTO.getImgUrl2()!=null&&!insertFoundationArticleDTO.getImgUrl2().isEmpty()){
            String imageUrl2=remoteFileService.uploadFile(insertFoundationArticleDTO.getImgUrl2(), CosPrefixConstant.ARTICLE_IMAGE).getData();
            if(StringUtil.isEmpty(imageUrl2)){
                return false;
            }
            foundationArticle.setImgUrl2(imageUrl2);
        }
        if(insertFoundationArticleDTO.getImgUrl3()!=null&&!insertFoundationArticleDTO.getImgUrl3().isEmpty()){
            String imageUrl3=remoteFileService.uploadFile(insertFoundationArticleDTO.getImgUrl3(), CosPrefixConstant.ARTICLE_IMAGE).getData();
            if(StringUtil.isEmpty(imageUrl3)){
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
        FoundationArticle foundationArticle=foundationArticleMapper.selectById(updateFoundationArticleDTO.getId());
        if(foundationArticle==null){
            return false;
        }
        //更新云端照片
        String imageUrl1=updateArticleUrl(foundationArticle.getImgUrl1(), updateFoundationArticleDTO.getImgUrl1());
        if(imageUrl1!=null){
            foundationArticle.setImgUrl1(imageUrl1);
        }
        String imageUrl2=updateArticleUrl(foundationArticle.getImgUrl2(), updateFoundationArticleDTO.getImgUrl2());
        if(imageUrl2!=null){
            foundationArticle.setImgUrl1(imageUrl2);
        }
        String imageUrl3=updateArticleUrl(foundationArticle.getImgUrl3(), updateFoundationArticleDTO.getImgUrl3());
        if(imageUrl3!=null){
            foundationArticle.setImgUrl3(imageUrl3);
        }
        //更新其他信息
        foundationArticle.setContent(updateFoundationArticleDTO.getContent());
        foundationArticle.setTitle(updateFoundationArticleDTO.getTitle());
        foundationArticle.setViewCount(updateFoundationArticleDTO.getViewCount());
        return foundationArticleMapper.updateById(foundationArticle)>0;
    }

    /**
     * 删除爱心基金公告
     * @param articleId
     * @return
     */
    @Transactional
    @Override
    public boolean deleteFoundationArticle(Long articleId) {
        FoundationArticle foundationArticle=foundationArticleMapper.selectById(articleId);
        if(foundationArticle==null){
            return false;
        }
        boolean flag=true;
        //将云端照片删除
        if(!StringUtil.isEmpty(foundationArticle.getImgUrl1())){
            remoteFileService.deleteFile(foundationArticle.getImgUrl1(), CosPrefixConstant.ARTICLE_IMAGE);
        }
        if(!StringUtil.isEmpty(foundationArticle.getImgUrl2())){
            remoteFileService.deleteFile(foundationArticle.getImgUrl2(), CosPrefixConstant.ARTICLE_IMAGE);
        }
        if(!StringUtil.isEmpty(foundationArticle.getImgUrl3())){
            remoteFileService.deleteFile(foundationArticle.getImgUrl3(), CosPrefixConstant.ARTICLE_IMAGE);
        }
        if(foundationArticleMapper.deleteById(articleId)<=0);{
            flag=false;
        }
        return flag;
    }

    /**
     * 获取爱心基金公告
     * @param articleId
     * @return
     */
    @Override
    public FoundationArticle getFoundationArticle(Long articleId) {
        FoundationArticle foundationArticle=foundationArticleMapper.selectById(articleId);
        if(foundationArticle==null){
            return null;
        }
        //更新浏览数
        Long viewCount=foundationArticle.getViewCount()+1;
        foundationArticle.setViewCount(viewCount);
        foundationArticleMapper.updateById(foundationArticle);
        //获取图片的在线链接
        String url1=getArticleUrl(foundationArticle.getImgUrl1());
        foundationArticle.setImgUrl1(url1);
        String url2=getArticleUrl(foundationArticle.getImgUrl2());
        foundationArticle.setImgUrl2(url2);
        String url3=getArticleUrl(foundationArticle.getImgUrl3());
        foundationArticle.setImgUrl3(url3);
        return foundationArticle;
    }

    /**
     * 分页查询爱心基金公告
     * @param searchFoundationPageDTO
     * @return
     */
    @Override
    public SearchFoundationPageVO searchFoundationByPage(SearchFoundationPageDTO searchFoundationPageDTO) {
        Page<FoundationArticle> page = new Page<>(searchFoundationPageDTO.getPage(), searchFoundationPageDTO.getPageSize());
        foundationArticleMapper.pageQuery(page,searchFoundationPageDTO);
        SearchFoundationPageVO searchFoundationPageVO=new SearchFoundationPageVO(page.getTotal(),page.getRecords());
        for(FoundationArticle foundationArticle:searchFoundationPageVO.getList()){
            //获取图片的在线链接
            String url1=getArticleUrl(foundationArticle.getImgUrl1());
            foundationArticle.setImgUrl1(url1);
            String url2=getArticleUrl(foundationArticle.getImgUrl2());
            foundationArticle.setImgUrl2(url2);
            String url3=getArticleUrl(foundationArticle.getImgUrl3());
            foundationArticle.setImgUrl3(url3);
        }
        return searchFoundationPageVO;
    }


    /**
     *
     * @param url 原有文章中的照片名
     * @param file  更新的照片
     * @return
     */
    public String updateArticleUrl(String url, MultipartFile file) {
        if(file!=null&&!file.isEmpty()){
            //删除旧的照片
            if(!StringUtil.isEmpty(url)){
                remoteFileService.deleteFile(url,CosPrefixConstant.ARTICLE_IMAGE);
            }
            //上传新的照片
            String imageUrl=remoteFileService.uploadFile(file, CosPrefixConstant.ARTICLE_IMAGE).getData();
            //返回文件名
            return imageUrl;
        }
        return null;
    }

    /**
     * 获取照片的在线链接
     * @param fileName
     * @return
     */
    public String getArticleUrl(String fileName) {
        if(StringUtil.isEmpty(fileName)){
            return null;
        }
        String url=remoteFileService.getPhotoUrl(fileName,CosPrefixConstant.ARTICLE_IMAGE).getData();
        return url;
    }

}