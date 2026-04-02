package cn.iocoder.yudao.module.erp.service.production;

import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpBomDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpBomItemDO;
import cn.iocoder.yudao.module.erp.dal.mysql.production.ErpBomItemMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.production.ErpBomMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.bom.ErpBomPageReqVO;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
public class ErpBomServiceImpl implements ErpBomService {

    @Resource
    private ErpBomMapper bomMapper;
    @Resource
    private ErpBomItemMapper bomItemMapper;
    @Resource
    private ErpNoRedisDAO noRedisDAO;
    @Resource
    private ErpProductService productService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBom(ErpBomDO bom, List<ErpBomItemDO> items) {
        // 1. 校验产品存在
        productService.getProduct(bom.getProductId()); // 不存在会抛异常 PRODUCT_NOT_EXISTS

        // 2. 校验同一产品同版本不重复（如有 version 字段）
        ErpBomDO existBom = bomMapper.selectByProductId(bom.getProductId());
        if (existBom != null && bom.getVersion() != null && bom.getVersion().equals(existBom.getVersion())) {
            throw exception(BOM_NOT_EXISTS); // 复用，实际含义：BOM 已存在
        }

        // 3. 校验 BOM 明细中的物料存在
        if (items != null && !items.isEmpty()) {
            Set<Long> materialIds = items.stream().map(ErpBomItemDO::getMaterialId).collect(Collectors.toSet());
            productService.validProductList(materialIds);
        }

        // 4. 生成 BOM 编号并插入
        String bomNo = generateBomNo();
        bom.setBomNo(bomNo);
        bomMapper.insert(bom);

        if (items != null) {
            for (ErpBomItemDO item : items) {
                item.setBomId(bom.getId());
                bomItemMapper.insert(item);
            }
        }
        return bom.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBom(ErpBomDO bom, List<ErpBomItemDO> items) {
        // 校验 BOM 存在
        ErpBomDO existBom = bomMapper.selectById(bom.getId());
        if (existBom == null) {
            throw exception(BOM_NOT_EXISTS);
        }

        // 校验 BOM 明细中的物料存在
        if (items != null && !items.isEmpty()) {
            Set<Long> materialIds = items.stream().map(ErpBomItemDO::getMaterialId).collect(Collectors.toSet());
            productService.validProductList(materialIds);
        }

        bomMapper.updateById(bom);
        bomItemMapper.deleteByBomId(bom.getId());

        if (items != null) {
            for (ErpBomItemDO item : items) {
                item.setBomId(bom.getId());
                bomItemMapper.insert(item);
            }
        }
    }

    @Override
    public void deleteBom(Long id) {
        // 校验 BOM 存在
        ErpBomDO bom = bomMapper.selectById(id);
        if (bom == null) {
            throw exception(BOM_NOT_EXISTS);
        }
        bomMapper.deleteById(id);
        bomItemMapper.deleteByBomId(id);
    }

    @Override
    public ErpBomDO getBom(Long id) {
        return bomMapper.selectById(id);
    }

    @Override
    public List<ErpBomItemDO> getBomItems(Long bomId) {
        return bomItemMapper.selectListByBomId(bomId);
    }

    @Override
    public String generateBomNo() {
        return noRedisDAO.generate("BOM");
    }

    @Override
    public PageResult<ErpBomDO> getBomPage(ErpBomPageReqVO pageReqVO) {
        return bomMapper.selectPage(pageReqVO);
    }

}
