package com.curtain.mapper;

import com.curtain.entity.CurtainProduct;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 窗帘产品Mapper接口
 */
public interface ProductMapper {

    /** 查询产品列表（带条件） */
    List<CurtainProduct> selectList(@Param("name") String name,
                                     @Param("categoryId") Long categoryId,
                                     @Param("status") Integer status);

    /** 根据ID查询产品 */
    CurtainProduct selectById(@Param("id") Long id);

    /** 新增产品 */
    int insert(CurtainProduct product);

    /** 更新产品 */
    int update(CurtainProduct product);

    /** 删除产品 */
    int deleteById(@Param("id") Long id);

    /** 查询所有上架的产品（用于下拉选择） */
    List<CurtainProduct> selectAllEnabled();

    /** 查询产品销量TOP5 */
    List<Map<String, Object>> selectTopSales();

    /** 查询产品总数 */
    int selectCount();
}
