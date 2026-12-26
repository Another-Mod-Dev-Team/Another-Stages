package net.unfamily.anotherstages.compat.jade;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade entrypoint. Client-only types live in {@link AnotherStagesJadeClient}
 * so a dedicated server can instantiate this plugin.
 */
@WailaPlugin
public final class AnotherStagesJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        AnotherStagesJadeClient.register(registration);
    }
}
