package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.download.CrmDownloadFilePageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmDownloadFileDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 下载中心 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmDownloadFileMapper extends BaseMapperX<CrmDownloadFileDO> {

    default PageResult<CrmDownloadFileDO> selectPage(CrmDownloadFilePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmDownloadFileDO>()
                .likeIfPresent(CrmDownloadFileDO::getFileName, reqVO.getFileName())
                .eqIfPresent(CrmDownloadFileDO::getFileType, reqVO.getFileType())
                .eqIfPresent(CrmDownloadFileDO::getFileCategory, reqVO.getFileCategory())
                .eqIfPresent(CrmDownloadFileDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CrmDownloadFileDO::getCreator, reqVO.getCreator())
                .betweenIfPresent(CrmDownloadFileDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CrmDownloadFileDO::getId));
    }

    default List<CrmDownloadFileDO> selectListByCreator(String creator) {
        return selectList(CrmDownloadFileDO::getCreator, creator);
    }

    default List<CrmDownloadFileDO> selectListByRelation(Long relationId, String relationType) {
        return selectList(new LambdaQueryWrapperX<CrmDownloadFileDO>()
                .eq(CrmDownloadFileDO::getRelationId, relationId)
                .eq(CrmDownloadFileDO::getRelationType, relationType));
    }

}
