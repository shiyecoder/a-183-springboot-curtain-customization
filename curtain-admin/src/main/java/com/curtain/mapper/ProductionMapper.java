package com.curtain.mapper;

import com.curtain.entity.ProductionTask;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 生产任务Mapper接口
 */
public interface ProductionMapper {

    /** 查询生产任务列表（带条件） */
    List<ProductionTask> selectList(@Param("taskNo") String taskNo,
                                    @Param("status") Integer status,
                                    @Param("assignedTo") String assignedTo);

    /** 根据ID查询生产任务 */
    ProductionTask selectById(@Param("id") Long id);

    /** 根据订单ID查询生产任务 */
    ProductionTask selectByOrderId(@Param("orderId") Long orderId);

    /** 新增生产任务 */
    int insert(ProductionTask task);

    /** 更新生产任务 */
    int update(ProductionTask task);

    /** 删除生产任务 */
    int deleteById(@Param("id") Long id);

    /** 查询各状态任务数量 */
    List<Map<String, Object>> selectStatusCount();
}
