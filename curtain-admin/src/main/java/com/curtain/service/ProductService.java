package com.curtain.service;

import com.curtain.common.PageResult;
import com.curtain.entity.CurtainProduct;
import com.curtain.mapper.ProductMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

/**
 * 窗帘产品服务类
 */
@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    /** 分页查询产品列表 */
    public PageResult<CurtainProduct> getList(int pageNum, int pageSize, String name, Long categoryId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<CurtainProduct> list = productMapper.selectList(name, categoryId, status);
        PageInfo<CurtainProduct> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /** 根据ID查询产品 */
    public CurtainProduct getById(Long id) {
        return productMapper.selectById(id);
    }

    /** 新增产品 */
    public void add(CurtainProduct product) {
        productMapper.insert(product);
    }

    /** 更新产品 */
    public void update(CurtainProduct product) {
        productMapper.update(product);
    }

    /** 删除产品 */
    public void delete(Long id) {
        productMapper.deleteById(id);
    }

    /** 查询所有上架的产品 */
    public List<CurtainProduct> getAllEnabled() {
        return productMapper.selectAllEnabled();
    }

    /** 查询产品销量TOP5 */
    public List<Map<String, Object>> getTopSales() {
        return productMapper.selectTopSales();
    }

    /** 查询产品总数 */
    public int getCount() {
        return productMapper.selectCount();
    }
}
