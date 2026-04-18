package cn.iocoder.yudao.module.databi.controller.admin.font;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.font.vo.FontRespVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.font.CustomFontDO;
import cn.iocoder.yudao.module.databi.dal.mysql.font.CustomFontMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 自定义字体")
@RestController
@RequestMapping("/databi/font")
@Validated
public class FontController {

    @Resource
    private CustomFontMapper customFontMapper;

    @PostMapping("/upload")
    @Operation(summary = "上传字体文件")
    @PreAuthorize("@ss.hasPermission('databi:font:create')")
    public CommonResult<Long> uploadFont(@RequestParam("file") MultipartFile file,
                                         @RequestParam("name") String name,
                                         @RequestParam("fontFamily") String fontFamily) {
        // TODO: 实现字体上传逻辑（上传文件到OSS，保存记录）
        CustomFontDO fontDO = new CustomFontDO();
        fontDO.setName(name);
        fontDO.setFontFamily(fontFamily);
        fontDO.setFileSize(file.getSize());
        fontDO.setStatus(0);
        customFontMapper.insert(fontDO);
        return success(fontDO.getId());
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除字体")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:font:delete')")
    public CommonResult<Boolean> deleteFont(@RequestParam("id") Long id) {
        customFontMapper.deleteById(id);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获得字体列表")
    @PreAuthorize("@ss.hasPermission('databi:font:query')")
    public CommonResult<List<FontRespVO>> getFontList() {
        List<CustomFontDO> list = customFontMapper.selectList();
        return success(BeanUtils.toBean(list, FontRespVO.class));
    }

    @GetMapping("/css")
    @Operation(summary = "获得字体CSS（公开接口）")
    public CommonResult<String> getFontCss() {
        List<CustomFontDO> list = customFontMapper.selectList();
        StringBuilder css = new StringBuilder();
        for (CustomFontDO font : list) {
            css.append("@font-face { font-family: '").append(font.getFontFamily())
               .append("'; src: url('").append(font.getFileUrl()).append("'); }\n");
        }
        return success(css.toString());
    }

}
