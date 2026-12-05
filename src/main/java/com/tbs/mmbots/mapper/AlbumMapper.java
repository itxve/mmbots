package com.tbs.mmbots.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tbs.mmbots.entity.Album;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AlbumMapper extends BaseMapper<Album> {
}