package co.yixiang.mall.biz.schedule;

import co.yixiang.mall.biz.service.admin.dashboard.service.DashboardService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 统计dashboard数据
 *
 * @author yshop
 * @date 2023/01/03
 */
@Component
public class DashboardSchedule {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 统计dashboard数据- 每天凌晨零点零1分点执行
     * @param s
     * @return
     */
    @XxlJob("co.yixiang.DashboardSchedule.autoStatistics")
    public ReturnT<String> autoStatistics(String s) {
        XxlJobHelper.log("统计dashboard数据开始." + XxlJobHelper.getShardIndex());
        try {
            dashboardService.autoStatistics();
        } catch (Exception e) {
            XxlJobHelper.log("统计dashboard数据异常：" + e);
            return ReturnT.FAIL;
        }
        XxlJobHelper.log("统计dashboard数据完成."+XxlJobHelper.getShardTotal());
        return ReturnT.SUCCESS;
    }

}
