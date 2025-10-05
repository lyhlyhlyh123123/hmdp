package com.hmdp.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

import static com.hmdp.utils.RedisConstants.CACHE_SHOP_TYPE_KEY;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Override
    public Result queryTypeList() {

        List<String> wholeList = stringRedisTemplate.opsForList().range(CACHE_SHOP_TYPE_KEY, 0, -1);
        List<ShopType> shopTypeList = null;
        if (wholeList != null) {
            shopTypeList = wholeList.stream().map(shopType -> JSONUtil.toBean(shopType, ShopType.class)).toList();
        }

        if (shopTypeList != null && !shopTypeList.isEmpty()) {
            return Result.ok(shopTypeList);
        }
        shopTypeList = query().orderByAsc("sort").list();
        if (shopTypeList == null) {
            return Result.fail("店铺类型不存在");
        }
        // 逐个存
        for (ShopType st : shopTypeList) {
            stringRedisTemplate.opsForList().rightPush(CACHE_SHOP_TYPE_KEY, JSONUtil.toJsonStr(st));
        }
        // 此时 leftPop 就是 FIFO，rightPop 就是 LIFO


        return Result.ok(shopTypeList);
    }

}
