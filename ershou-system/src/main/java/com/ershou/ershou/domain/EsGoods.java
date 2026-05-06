package com.ershou.ershou.domain;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.ershou.common.core.domain.BaseEntity;

/**
 * 二手商品
 */
public class EsGoods extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long goodsId;

    @NotBlank(message = "商品标题不能为空")
    @Size(max = 128, message = "标题长度不能超过128个字符")
    private String title;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;

    @Size(max = 32, message = "成色标签长度不能超过32个字符")
    private String qualityTag;

    private String images;

    private String description;

    private Long sellerUserId;

    private Integer stock;

    private String auditStatus;

    private String auditRemark;

    private String saleStatus;

    private String delFlag;

    /** 卖家昵称（查询填充） */
    private transient String sellerNickName;
    /** 分类名称 */
    private transient String categoryName;
    /** 当前用户是否已收藏 */
    private transient Boolean favorited;

    public Long getGoodsId()
    {
        return goodsId;
    }

    public void setGoodsId(Long goodsId)
    {
        this.goodsId = goodsId;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public Long getCategoryId()
    {
        return categoryId;
    }

    public void setCategoryId(Long categoryId)
    {
        this.categoryId = categoryId;
    }

    public BigDecimal getPrice()
    {
        return price;
    }

    public void setPrice(BigDecimal price)
    {
        this.price = price;
    }

    public String getQualityTag()
    {
        return qualityTag;
    }

    public void setQualityTag(String qualityTag)
    {
        this.qualityTag = qualityTag;
    }

    public String getImages()
    {
        return images;
    }

    public void setImages(String images)
    {
        this.images = images;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public Long getSellerUserId()
    {
        return sellerUserId;
    }

    public void setSellerUserId(Long sellerUserId)
    {
        this.sellerUserId = sellerUserId;
    }

    public Integer getStock()
    {
        return stock;
    }

    public void setStock(Integer stock)
    {
        this.stock = stock;
    }

    public String getAuditStatus()
    {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus)
    {
        this.auditStatus = auditStatus;
    }

    public String getAuditRemark()
    {
        return auditRemark;
    }

    public void setAuditRemark(String auditRemark)
    {
        this.auditRemark = auditRemark;
    }

    public String getSaleStatus()
    {
        return saleStatus;
    }

    public void setSaleStatus(String saleStatus)
    {
        this.saleStatus = saleStatus;
    }

    public String getDelFlag()
    {
        return delFlag;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }

    public String getSellerNickName()
    {
        return sellerNickName;
    }

    public void setSellerNickName(String sellerNickName)
    {
        this.sellerNickName = sellerNickName;
    }

    public String getCategoryName()
    {
        return categoryName;
    }

    public void setCategoryName(String categoryName)
    {
        this.categoryName = categoryName;
    }

    public Boolean getFavorited()
    {
        return favorited;
    }

    public void setFavorited(Boolean favorited)
    {
        this.favorited = favorited;
    }
}