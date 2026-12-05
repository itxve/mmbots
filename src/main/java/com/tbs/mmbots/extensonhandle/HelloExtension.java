package com.tbs.mmbots.extensonhandle;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.abilitybots.api.objects.Ability;
import org.telegram.telegrambots.abilitybots.api.objects.Locality;
import org.telegram.telegrambots.abilitybots.api.objects.Privacy;
import org.telegram.telegrambots.abilitybots.api.util.AbilityExtension;

@Component
public class HelloExtension implements AbilityExtension {


    public Ability hello() {
        return Ability.builder()
                .name("hi")
                // 聊天类型
                .locality(Locality.ALL)
                .privacy(Privacy.PUBLIC)
                .action((ctx) -> {
                    ctx.bot().getSilent().send("Hi " + ctx.firstArg(), ctx.chatId());
                })
                .build();
    }

    public Ability hellom() {
        return Ability.builder()
                .name("him")
                // 聊天类型
                .locality(Locality.ALL)
                .privacy(Privacy.PUBLIC)
                .action((ctx) -> {
                    ctx.bot().getSilent().send("HiM " + ctx.firstArg(), ctx.chatId());
                })
                .build();
    }


}
