package com.curtain.service;

import com.curtain.common.PageResult;
import com.curtain.entity.CurtainOrder;
import com.curtain.entity.ProductionTask;
import com.curtain.mapper.ProductionMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 生产任务服务类
 */
@Service
public class ProductionService {

    @Autowired
    private ProductionMapper productionMapper;

    /** 分页查询生产任务列表 */
    public PageResult<ProductionTask> getList(int pageNum, int pageSize, String taskNo, Integer status, String assignedTo) {
        PageHelper.startPage(pageNum, pageSize);
        List<ProductionTask> list = productionMapper.selectList(taskNo, status, assignedTo);
        PageInfo<ProductionTask> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /** 根据ID查询生产任务 */
    public ProductionTask getById(Long id) {
        return productionMapper.selectById(id);
    }

    /** 新增生产任务 */
    public void add(ProductionTask task) {
        // 自动生成任务编号
        String dateStr = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String taskNo = "TASK" + dateStr + String.format("%04d", System.currentTimeMillis() % 10000);
        task.setTaskNo(taskNo);
        if (task.getStatus() == null) {
            task.setStatus(0);
        }
        if (task.getQualityStatus() == null) {
            task.setQualityStatus(0);
        }
        productionMapper.insert(task);
    }

    /** 按订单创建或启动生产任务 */
    @Transactional
    public void createOrStartByOrder(CurtainOrder order) {
        ProductionTask existTask = productionMapper.selectByOrderId(order.getId());
        if (existTask == null) {
            ProductionTask task = new ProductionTask();
            task.setOrderId(order.getId());
            task.setStatus(1);
            task.setStartTime(new Date());
            task.setQualityStatus(0);
            task.setRemark("订单转入生产自动生成");
            add(task);
            return;
        }
        existTask.setStatus(1);
        if (existTask.getStartTime() == null) {
            existTask.setStartTime(new Date());
        }
        if (existTask.getRemark() == null || existTask.getRemark().isEmpty()) {
            existTask.setRemark("订单转入生产自动更新");
        }
        productionMapper.update(existTask);
    }

    /** 按订单完成生产任务 */
    @Transactional
    public void completeByOrderId(Long orderId) {
        ProductionTask existTask = productionMapper.selectByOrderId(orderId);
        if (existTask == null) {
            return;
        }
        existTask.setStatus(2);
        if (existTask.getEndTime() == null) {
            existTask.setEndTime(new Date());
        }
        productionMapper.update(existTask);
    }

    /** 更新生产任务 */
    public void update(ProductionTask task) {
        productionMapper.update(task);
    }

    /** 删除生产任务 */
    public void delete(Long id) {
        productionMapper.deleteById(id);
    }

    /** 查询各状态任务数量 */
    public List<Map<String, Object>> getStatusCount() {
        return productionMapper.selectStatusCount();
    }
}
