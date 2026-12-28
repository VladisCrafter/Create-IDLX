package com.vladiscrafter.createidlx.foundation.events;

import com.vladiscrafter.createidlx.infrastructure.command.CreateIDLXCommands;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber
public class CreateIDLXCommonEvents {
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        CreateIDLXCommands.register(event.getDispatcher());
    }
}
