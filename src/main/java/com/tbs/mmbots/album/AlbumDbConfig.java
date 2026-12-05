package com.tbs.mmbots.album;

import org.mapdb.DB;
import org.mapdb.DBMaker;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Configuration
public class AlbumDbConfig {

    @Bean(destroyMethod = "close")
    public DB albumDb() {
        return DBMaker.fileDB(new File("album.db"))
                .fileMmapEnableIfSupported()
                .transactionEnable()
                .closeOnJvmShutdown()
                .make();
    }
}