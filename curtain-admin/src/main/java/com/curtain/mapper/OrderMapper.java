package com.curtain.mapper;

import com.curtain.entity.CurtainOrder;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 订单Mapper接口
 */
public interface OrderMapper {

    /** 查询订单列表（带条件） */
    List<CurtainOrder> selectList(@Param("orderNo") String orderNo,
                                   @Param("status") Integer status,
                                   @Param("userId") Long userId,
                                   @Param("customerName") String customerName);

    /** 根据ID查询订单 */
    CurtainOrder selectById(@Param("id") Long id);

    /** 新增订单 */
    int insert(CurtainOrder order);

    /** 更新订单 */
    int update(CurtainOrder order);

    /** 删除订单 */
    int deleteById(@Param("id") Long id);

    /** 更新订单状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 更新支付状态 */
    int updatePaymentStatus(@Param("id") Long id, @Param("paymentStatus") Integer paymentStatus,
                            @Param("paymentTime") java.util.Date paymentTime, @Param("status") Integer status);

    /** 更新退款状态 */
    int updateRefundStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 查询订单总数 */
    int selectCount();

    /** 查询各状态订单数量 */
    List<Map<String, Object>> selectStatusCount();

    /** 查询近7天订单趋势 */
    List<Map<String, Object>> selectRecentDaysCount();

    /** 查询月度收入 */
    List<Map<String, Object>> selectMonthlyIncome();

    /** 查询总收入 */
    Map<String, Object> selectTotalIncome();
}
