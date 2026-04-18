package cn.iocoder.yudao.module.databi.controller.admin.favorite;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.favorite.vo.FavoriteRespVO;
import cn.iocoder.yudao.module.databi.controller.admin.favorite.vo.FavoriteSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.favorite.FavoriteDO;
import cn.iocoder.yudao.module.databi.service.favorite.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - DataBI 收藏")
@RestController
@RequestMapping("/databi/favorite")
@Validated
public class FavoriteController {

    @Resource
    private FavoriteService favoriteService;

    @PostMapping("/add")
    @Operation(summary = "添加收藏")
    public CommonResult<Boolean> addFavorite(@Valid @RequestBody FavoriteSaveReqVO reqVO) {
        favoriteService.add(getLoginUserId(), reqVO.getResourceType(), reqVO.getResourceId());
        return success(true);
    }

    @DeleteMapping("/remove")
    @Operation(summary = "取消收藏")
    public CommonResult<Boolean> removeFavorite(@Valid @RequestBody FavoriteSaveReqVO reqVO) {
        favoriteService.remove(getLoginUserId(), reqVO.getResourceType(), reqVO.getResourceId());
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获得收藏列表")
    public CommonResult<List<FavoriteRespVO>> getFavoriteList() {
        List<FavoriteDO> list = favoriteService.getList(getLoginUserId());
        return success(BeanUtils.toBean(list, FavoriteRespVO.class));
    }

}
