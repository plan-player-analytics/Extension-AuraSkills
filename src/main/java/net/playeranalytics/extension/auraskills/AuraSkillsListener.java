package net.playeranalytics.extension.auraskills;

import com.djrapitops.plan.extension.Caller;
import dev.aurelium.auraskills.api.event.skill.SkillLevelUpEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class AuraSkillsListener implements Listener {
    private final Caller caller;

    public AuraSkillsListener(Caller caller) {this.caller = caller;}

    @EventHandler
    public void onSkillLevelUpEvent(SkillLevelUpEvent event) {
        Player player = event.getPlayer();
        caller.updatePlayerData(player.getUniqueId(), player.getName());
    }
}