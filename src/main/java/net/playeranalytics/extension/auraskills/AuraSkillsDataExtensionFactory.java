package net.playeranalytics.extension.auraskills;

import com.djrapitops.plan.extension.Caller;
import com.djrapitops.plan.extension.DataExtension;
import com.djrapitops.plan.settings.ListenerService;
import dev.aurelium.auraskills.api.AuraSkillsApi;

import java.util.Optional;

public class AuraSkillsDataExtensionFactory {

    private static final String AURA_SKILLS_API_CLASS = "dev.aurelium.auraskills.api.AuraSkillsApi";

    private boolean isAvailable() {
        try {
            Class.forName(AURA_SKILLS_API_CLASS);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public Optional<DataExtension> createExtension() {
        if (!isAvailable()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new AuraSkillsDataExtension(AuraSkillsApi.get()));
        } catch (IllegalStateException e) {
            return Optional.empty();
        }
    }

    public void registerListeners(Caller caller) {
        ListenerService.getInstance().registerListenerForPlan(new AuraSkillsListener(caller));
    }
}
