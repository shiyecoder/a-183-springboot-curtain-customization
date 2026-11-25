package com.curtain.service;

import com.curtain.common.PageResult;
import com.curtain.entity.CurtainCategory;
import com.curtain.mapper.CategoryMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 窗帘分类服务类
 */
@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    /** 分页查询分类列表 */
    public PageResult<CurtainCategory> getList(int pageNum, int pageSize, String name, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<CurtainCategory> list = categoryMapper.selectList(name, status);
        PageInfo<CurtainCategory> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /** 根据ID查询分类 */
    public CurtainCategory getById(Long id) {
        return categoryMapper.selectById(id);
    }

    /** 新增分类 */
    public void add(CurtainCategory category) {
        categoryMapper.insert(category);
    }

    /** 更新分类 */
    public void update(CurtainCategory category) {
        categoryMapper.update(category);
    }

    /** 删除分类 */
    public void delete(Long id) {
        categoryMapper.deleteById(id);
    }

    /** 查询所有启用的分类（用于下拉选择） */
    public List<CurtainCategory> getAllEnabled() {
        return categoryMapper.selectAllEnabled();
    }
}
