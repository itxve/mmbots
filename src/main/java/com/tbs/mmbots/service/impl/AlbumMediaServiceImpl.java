package com.tbs.mmbots.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tbs.mmbots.entity.Album;
import com.tbs.mmbots.mapper.AlbumMapper;
import com.tbs.mmbots.service.AlbumMediaService;
import org.springframework.stereotype.Service;

@Service
public class AlbumMediaServiceImpl
        extends ServiceImpl<AlbumMapper, Album>
        implements AlbumMediaService {

}