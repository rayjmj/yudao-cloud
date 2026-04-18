package cn.iocoder.yudao.module.databi.service.screen;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.screen.ScreenComponentDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.screen.ScreenDO;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * DataBI 数据大屏 Service 接口
 *
 * @author DataBI
 */
public interface ScreenService {

    /**
     * 创建数据大屏
     *
     * @param screen 大屏信息
     * @return 编号
     */
    Long createScreen(@Valid ScreenDO screen);

    /**
     * 更新数据大屏
     *
     * @param screen 更新信息
     */
    void updateScreen(@Valid ScreenDO screen);

    /**
     * 删除数据大屏
     *
     * @param id 编号
     */
    void deleteScreen(Long id);

    /**
     * 获得数据大屏
     *
     * @param id 编号
     * @return 数据大屏
     */
    ScreenDO getScreen(Long id);

    /**
     * 获得数据大屏分页
     *
     * @param pageParam 分页参数
     * @return 数据大屏分页
     */
    PageResult<ScreenDO> getScreenPage(PageParam pageParam);

    /**
     * 获得数据大屏详情（包含组件列表）
     *
     * @param id 编号
     * @return 大屏详情，key 为 screen 和 components
     */
    Map<String, Object> getDetail(Long id);

    /**
     * 发布/取消发布数据大屏
     *
     * @param id 大屏编号
     * @param publish true=发布，false=取消发布
     */
    void publish(Long id, boolean publish);

    /**
     * 回滚数据大屏到已发布快照
     *
     * @param id 大屏编号
     */
    void revert(Long id);

    /**
     * 批量保存大屏组件
     *
     * @param screenId 大屏编号
     * @param components 组件列表
     */
    void saveComponentsBatch(Long screenId, List<ScreenComponentDO> components);

    /**
     * 获得大屏组件列表
     *
     * @param screenId 大屏编号
     * @return 组件列表
     */
    List<ScreenComponentDO> getComponents(Long screenId);

}
