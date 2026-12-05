package com.tbs.mmbots.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_album")
public class Album implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 相册组ID
     */
    private String mediaGroupId;

    /**
     * 媒体信息JSON(含file_id/file_type等),可空
     */
    private String media;

    /**
     * 图片/媒体文字说明,可空
     */
    private String caption;

    /**
     * 会话ID
     */
    private Long chatId;

    /**
     * 发送用户ID
     */
    private Long userId;

    /**
     * 发送用户Name
     */
    private String userName;

    /**
     * 消息ID
     */
    private Long msgId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}