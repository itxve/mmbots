CREATE DATABASE IF NOT EXISTS `mmbots`
  DEFAULT CHARSET utf8mb4
  COLLATE utf8mb4_general_ci;

USE `mmbots`;
DROP TABLE IF EXISTS `t_album`;
CREATE TABLE `t_album`(
     `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
     `media_group_id` VARCHAR(64)  NOT NULL COMMENT '相册组ID',
    `media`          TEXT         NULL COMMENT '媒体信息JSON(含file_id/file_type等,可空)',
    `caption`        VARCHAR(300)      NULL COMMENT '消息text、图片/媒体文字说明,可空',
    `chat_id`        BIGINT       NOT NULL COMMENT '会话ID',
    `user_id`        BIGINT       NOT NULL COMMENT '发送用户ID',
    `user_name`      VARCHAR(64)  NOT NULL COMMENT '发送用户name',
    `msg_id`         BIGINT       NOT NULL COMMENT '消息ID',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_media_group` (`media_group_id`),
    KEY `idx_user` (`user_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='相册媒体';