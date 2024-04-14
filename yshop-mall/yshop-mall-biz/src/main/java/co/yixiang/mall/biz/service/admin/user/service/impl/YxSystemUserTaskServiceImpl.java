/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.service.admin.user.service.impl;

import cn.hutool.core.util.NumberUtil;
import co.yixiang.common.core.enums.ShopCommonEnum;
import co.yixiang.common.core.utils.FileUtil;
import co.yixiang.common.mproot.common.service.impl.BaseServiceImpl;
import co.yixiang.common.mproot.common.utils.QueryHelpPlus;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.mall.biz.service.admin.order.mapper.StoreOrderMapper;
import co.yixiang.mall.biz.service.admin.user.service.YxSystemUserTaskService;
import co.yixiang.mall.biz.service.admin.user.service.YxUserTaskFinishService;
import co.yixiang.mall.biz.service.admin.user.mapper.SystemUserTaskMapper;
import co.yixiang.mall.biz.service.admin.user.mapper.UserBillMapper;
import co.yixiang.mall.biz.service.admin.user.mapper.YxUserTaskFinishMapper;
import co.yixiang.mall.biz.service.admin.user.service.YxSystemUserLevelService;
import co.yixiang.mall.biz.service.admin.user.service.YxUserBillService;
import co.yixiang.mall.common.shop.domain.YxSystemUserLevel;
import co.yixiang.mall.common.mall.domain.YxSystemUserTask;
import co.yixiang.mall.common.mall.domain.YxUserTaskFinish;
import co.yixiang.mall.common.mall.dto.TaskDto;
import co.yixiang.mall.common.mall.dto.YxSystemUserTaskDto;
import co.yixiang.mall.common.mall.dto.YxSystemUserTaskQueryCriteria;
import co.yixiang.mall.common.mall.vo.YxSystemUserTaskQueryVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
* @author hupeng
* @date 2020-05-12
*/
@Service
@Transactional(propagation = Propagation.SUPPORTS, readOnly = true, rollbackFor = Exception.class)
public class YxSystemUserTaskServiceImpl extends BaseServiceImpl<SystemUserTaskMapper, YxSystemUserTask> implements YxSystemUserTaskService {

    @Autowired
    private IGenerator generator;
    @Autowired
    private YxSystemUserLevelService systemUserLevelService;

    @Autowired
    private SystemUserTaskMapper yxSystemUserTaskMapper;
    @Autowired
    private YxUserTaskFinishMapper yxUserTaskFinishMapper;

    @Autowired
    private UserBillMapper userBillMapper;
    @Autowired
    private StoreOrderMapper storeOrderMapper;

    @Autowired
    private YxUserTaskFinishService userTaskFinishService;
    @Autowired
    private YxUserBillService userBillService;





    /**
     * 获取已经完成的任务数量
     * @param levelId 等级id
     * @param uid uid
     * @return int
     */
    @Override
    public int getTaskComplete(int levelId, Long uid) {
        List<YxSystemUserTask> list = this.lambdaQuery()
                .eq(YxSystemUserTask::getLevelId,levelId)
                .eq(YxSystemUserTask::getIsShow, ShopCommonEnum.SHOW_1.getValue())
                .list();
        List<Integer> taskIds = list.stream().map(YxSystemUserTask::getId)
                .collect(Collectors.toList());
        if(taskIds.isEmpty()) {
            return 0;
        }

        int count = yxUserTaskFinishMapper.selectCount(Wrappers.<YxUserTaskFinish>lambdaQuery()
                .in(YxUserTaskFinish::getTaskId,taskIds)
                .eq(YxUserTaskFinish::getUid,uid));
        return count;
    }

    /**
     * 获取等级会员任务列表
     * @param levelId 等级id
     * @param uid uid
     * @return TaskDto
     */
    @Override
    public TaskDto getTaskList(int levelId, Long uid) {
        LambdaQueryWrapper<YxSystemUserTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(YxSystemUserTask::getLevelId,levelId)
                .eq(YxSystemUserTask::getIsShow, ShopCommonEnum.SHOW_1.getValue())
                .orderByDesc(YxSystemUserTask::getSort);
        List<YxSystemUserTaskQueryVo> list = generator.convert(yxSystemUserTaskMapper
                .selectList(wrapper),YxSystemUserTaskQueryVo.class);

        TaskDto taskDTO = new TaskDto();
        taskDTO.setList(list);
        taskDTO.setReachCount(this.getTaskComplete(levelId,uid));
        taskDTO.setTask(this.tidyTask(list,uid));

        return taskDTO;
    }


    /**
     * 设置任务内容完成情况
     * @param task 任务列表
     * @param uid uid
     * @return list
     */
    private List<YxSystemUserTaskQueryVo> tidyTask(List<YxSystemUserTaskQueryVo> task,Long uid) {
        for (YxSystemUserTaskQueryVo taskQueryVo : task) {
            int count = userTaskFinishService.lambdaQuery()
                    .eq(YxUserTaskFinish::getTaskId,taskQueryVo.getId())
                    .eq(YxUserTaskFinish::getUid,uid)
                    .count();
            if(count > 0){
                taskQueryVo.setNewNumber(taskQueryVo.getNumber());
                taskQueryVo.setSpeed(100); //完成比例
                taskQueryVo.setFinish(ShopCommonEnum.IS_FINISH_1.getValue());
                taskQueryVo.setTaskTypeTitle("");
            }else{
                double sumNumber = 0d;
                String title = "";
                switch (taskQueryVo.getTaskType()){
                    case "SatisfactionIntegral":
                        sumNumber = userBillMapper.sumIntegral(uid);
                        title = "还需要{0}经验";
                        break;
                    case "ConsumptionAmount":
                        sumNumber = storeOrderMapper.sumPrice(uid);
                        title = "还需消费{0}元";
                        break;
                    case "CumulativeAttendance":
                        sumNumber = userBillService.cumulativeAttendance(uid);
                        title = "还需签到{0}天";
                        break;
                }

                if(sumNumber >= taskQueryVo.getNumber()){
                    userTaskFinishService.setFinish(uid,taskQueryVo.getId());
                    taskQueryVo.setFinish(ShopCommonEnum.IS_FINISH_1.getValue());
                    taskQueryVo.setSpeed(100);
                    taskQueryVo.setTaskTypeTitle("");
                    taskQueryVo.setNewNumber(taskQueryVo.getNumber());
                }else{
                    double numdata = NumberUtil.sub(taskQueryVo.getNumber().doubleValue(),sumNumber);
                    taskQueryVo.setTaskTypeTitle(MessageFormat.format(title,numdata));
                    double speed = NumberUtil.div(sumNumber,taskQueryVo.getNumber().doubleValue());
                    taskQueryVo.setSpeed(Double.valueOf(NumberUtil.mul(speed,100)).intValue());
                    taskQueryVo.setFinish(ShopCommonEnum.IS_FINISH_0.getValue());
                    taskQueryVo.setNewNumber(Double.valueOf(sumNumber).intValue());
                }
            }
        }

        return task;
    }


    //==========================================================//

    @Override
    //@Cacheable
    public Map<String, Object> queryAll(YxSystemUserTaskQueryCriteria criteria, Pageable pageable) {
        getPage(pageable);
        PageInfo<YxSystemUserTask> page = new PageInfo<>(queryAll(criteria));
        List<YxSystemUserTaskDto> systemUserTaskDTOS = generator.convert(page.getList(),YxSystemUserTaskDto.class);
        for (YxSystemUserTaskDto systemUserTaskDTO : systemUserTaskDTOS) {
            YxSystemUserLevel userLevel=systemUserLevelService.getById(systemUserTaskDTO.getLevelId());
            if(userLevel == null) {
                continue;
            }
            systemUserTaskDTO.setLevalName(userLevel.getName());
        }
        Map<String, Object> map = new LinkedHashMap<>(2);
        map.put("content", systemUserTaskDTOS);
        map.put("totalElements", page.getTotal());
        return map;
    }


    @Override
    //@Cacheable
    public List<YxSystemUserTask> queryAll(YxSystemUserTaskQueryCriteria criteria){
        return baseMapper.selectList(QueryHelpPlus.getPredicate(YxSystemUserTask.class, criteria));
    }


    @Override
    public void download(List<YxSystemUserTaskDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (YxSystemUserTaskDto yxSystemUserTask : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("任务名称", yxSystemUserTask.getName());
            map.put("配置原名", yxSystemUserTask.getRealName());
            map.put("任务类型", yxSystemUserTask.getTaskType());
            map.put("限定数", yxSystemUserTask.getNumber());
            map.put("等级id", yxSystemUserTask.getLevelId());
            map.put("排序", yxSystemUserTask.getSort());
            map.put("是否显示", yxSystemUserTask.getIsShow());
            map.put("是否务必达成任务,1务必达成,0=满足其一", yxSystemUserTask.getIsMust());
            map.put("任务说明", yxSystemUserTask.getIllustrate());
            map.put("新增时间", yxSystemUserTask.getAddTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}
