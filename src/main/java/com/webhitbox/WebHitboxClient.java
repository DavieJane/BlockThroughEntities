package com.webhitbox;

import net.fabricmc.api.ClientModInitializer;

public final class WebHitboxClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WebHitboxConfig.load();
    }
}
