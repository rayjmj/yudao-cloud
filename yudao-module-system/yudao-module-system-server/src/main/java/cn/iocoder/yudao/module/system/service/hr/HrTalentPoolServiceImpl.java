package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrTalentPoolRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrTalentPoolSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrTalentPoolDO;
import cn.iocoder.yudao.module.system.dal.mysql.hr.HrTalentPoolMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
public class HrTalentPoolServiceImpl implements HrTalentPoolService {

    @Resource
    private HrTalentPoolMapper talentPoolMapper;

    @Override
    public Long createTalentPool(HrTalentPoolSaveReqVO createReqVO) {
        HrTalentPoolDO pool = BeanUtils.toBean(createReqVO, HrTalentPoolDO.class);
        if (pool.getParentId() == null) {
            pool.setParentId(0L);
        }
        talentPoolMapper.insert(pool);
        return pool.getId();
    }

    @Override
    public void updateTalentPool(HrTalentPoolSaveReqVO updateReqVO) {
        if (talentPoolMapper.selectById(updateReqVO.getId()) == null) {
            throw exception(HR_TALENT_POOL_NOT_EXISTS);
        }
        HrTalentPoolDO updateObj = BeanUtils.toBean(updateReqVO, HrTalentPoolDO.class);
        talentPoolMapper.updateById(updateObj);
    }

    @Override
    public void deleteTalentPool(Long id) {
        if (talentPoolMapper.selectById(id) == null) {
            throw exception(HR_TALENT_POOL_NOT_EXISTS);
        }
        // 检查是否有子分组
        List<HrTalentPoolDO> children = talentPoolMapper.selectByParentId(id);
        if (!children.isEmpty()) {
            throw exception(HR_TALENT_POOL_HAS_CHILDREN);
        }
        talentPoolMapper.deleteById(id);
    }

    @Override
    public HrTalentPoolDO getTalentPool(Long id) {
        return talentPoolMapper.selectById(id);
    }

    @Override
    public List<HrTalentPoolDO> getTalentPoolList() {
        return talentPoolMapper.selectListOrderBySort();
    }

    @Override
    public List<HrTalentPoolRespVO> getTalentPoolTree() {
        List<HrTalentPoolDO> list = talentPoolMapper.selectListOrderBySort();
        List<HrTalentPoolRespVO> voList = BeanUtils.toBean(list, HrTalentPoolRespVO.class);
        // 构建树
        Map<Long, HrTalentPoolRespVO> map = voList.stream()
                .collect(Collectors.toMap(HrTalentPoolRespVO::getId, v -> v));
        List<HrTalentPoolRespVO> tree = new ArrayList<>();
        for (HrTalentPoolRespVO vo : voList) {
            Long parentId = vo.getParentId();
            if (parentId == null || parentId == 0L) {
                tree.add(vo);
            } else {
                HrTalentPoolRespVO parent = map.get(parentId);
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(vo);
                } else {
                    tree.add(vo); // 找不到父节点归为根
                }
            }
        }
        return tree;
    }

}
