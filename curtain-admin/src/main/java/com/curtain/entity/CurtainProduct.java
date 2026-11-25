package com.curtain.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 窗帘产品实体类
 * 对应数据库表 curtain_product
 */
public class CurtainProduct implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 产品ID */
    private Long id;

    /** 产品名称 */
    private String name;

    /** 分类ID */
    private Long categoryId;

    /** 默认材质ID */
    private Long materialId;

    /** 产品描述 */
    private String description;

    /** 产品图片 */
    private String image;

    /** 基础价格 */
    private BigDecimal basePrice;

    /** 最小宽度(米) */
    private BigDecimal minWidth;

    /** 最大宽度(米) */
    private BigDecimal maxWidth;

    /** 最小高度(米) */
    private BigDecimal minHeight;

    /** 最大高度(米) */
    private BigDecimal maxHeight;

    /** 风格 */
    private String style;

    /** 状态(0下架 1上架) */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 分类名称（非数据库字段，用于列表展示） */
    private String categoryName;

    /** 材质名称（非数据库字段，用于列表展示） */
    private String materialName;

    // Getter和Setter方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public Long getMaterialId() { return materialId; }
    public void setMaterialId(Long materialId) { this.materialId = materialId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }

    public BigDecimal getMinWidth() { return minWidth; }
    public void setMinWidth(BigDecimal minWidth) { this.minWidth = minWidth; }

    public BigDecimal getMaxWidth() { return maxWidth; }
    public void setMaxWidth(BigDecimal maxWidth) { this.maxWidth = maxWidth; }

    public BigDecimal getMinHeight() { return minHeight; }
    public void setMinHeight(BigDecimal minHeight) { this.minHeight = minHeight; }

    public BigDecimal getMaxHeight() { return maxHeight; }
    public void setMaxHeight(BigDecimal maxHeight) { this.maxHeight = maxHeight; }

    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
}
