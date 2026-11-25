package com.curtain.service;

import com.curtain.common.PageResult;
import com.curtain.entity.FabricMaterial;
import com.curtain.mapper.MaterialMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 面料材质服务类
 */
@Service
public class MaterialService {

    @Autowired
    private MaterialMapper materialMapper;

    /** 分页查询材质列表 */
    public PageResult<FabricMaterial> getList(int pageNum, int pageSize, String name, String texture, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<FabricMaterial> list = materialMapper.selectList(name, texture, status);
        PageInfo<FabricMaterial> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /** 根据ID查询材质 */
    public FabricMaterial getById(Long id) {
        return materialMapper.selectById(id);
    }

    /** 新增材质 */
    public void add(FabricMaterial material) {
        materialMapper.insert(material);
    }

    /** 更新材质 */
    public void update(FabricMaterial material) {
        materialMapper.update(material);
    }

    /** 扣减材质库存 */
    @Transactional
    public void deductStock(Long id, Integer quantity) {
        if (id == null || quantity == null || quantity <= 0) {
            return;
        }
        FabricMaterial material = materialMapper.selectById(id);
        if (material == null) {
            throw new RuntimeException("面料不存在");
        }
        int current = material.getStockQuantity() == null ? 0 : material.getStockQuantity();
        if (current < quantity) {
            throw new RuntimeException("面料库存不足：" + material.getName() + " 当前库存" + current + "，需扣减" + quantity);
        }
        materialMapper.updateStockQuantity(id, current - quantity);
    }

    /** 删除材质 */
    public void delete(Long id) {
        materialMapper.deleteById(id);
    }

    /** 查询所有启用的材质 */
    public List<FabricMaterial> getAllEnabled() {
        return materialMapper.selectAllEnabled();
    }
}
