/*
    Copyright(c) 2026 AuroraLS3

    The MIT License(MIT)

    Permission is hereby granted, free of charge, to any person obtaining a copy
    of this software and associated documentation files(the "Software"), to deal
    in the Software without restriction, including without limitation the rights
    to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
    copies of the Software, and to permit persons to whom the Software is
    furnished to do so, subject to the following conditions:

    The above copyright notice and this permission notice shall be included in
    all copies or substantial portions of the Software.

    THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
    IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
    FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
    AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
    LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
    OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
    THE SOFTWARE.
 */
package net.playeranalytics.extension.auraskills;

import com.djrapitops.plan.extension.DataExtension;
import com.djrapitops.plan.extension.Group;
import com.djrapitops.plan.extension.NotReadyException;
import com.djrapitops.plan.extension.annotation.*;
import com.djrapitops.plan.extension.builder.ExtensionDataBuilder;
import com.djrapitops.plan.extension.icon.Color;
import com.djrapitops.plan.extension.icon.Family;
import com.djrapitops.plan.extension.icon.Icon;
import com.djrapitops.plan.extension.statistic.Flags;
import com.djrapitops.plan.extension.statistic.Statistics;
import com.djrapitops.plan.extension.table.Table;
import dev.aurelium.auraskills.api.AuraSkillsApi;
import dev.aurelium.auraskills.api.ability.Abilities;
import dev.aurelium.auraskills.api.ability.Ability;
import dev.aurelium.auraskills.api.mana.ManaAbilities;
import dev.aurelium.auraskills.api.mana.ManaAbility;
import dev.aurelium.auraskills.api.registry.NamespacedId;
import dev.aurelium.auraskills.api.skill.Skill;
import dev.aurelium.auraskills.api.skill.Skills;
import dev.aurelium.auraskills.api.stat.Stat;
import dev.aurelium.auraskills.api.stat.Stats;
import dev.aurelium.auraskills.api.trait.Trait;
import dev.aurelium.auraskills.api.trait.Traits;
import dev.aurelium.auraskills.api.user.SkillsUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static net.playeranalytics.extension.auraskills.AuraSkillsDataExtension.*;

@TabInfo(tab = TAB_OVERVIEW, iconName = "circle", iconFamily = Family.SOLID, elementOrder = {})
@TabInfo(tab = TAB_STATS, iconName = "dna", iconFamily = Family.SOLID, elementOrder = {})
@TabInfo(tab = TAB_SKILLS, iconName = "brain", iconFamily = Family.SOLID, elementOrder = {})
@TabInfo(tab = TAB_JOBS, iconName = "briefcase", iconFamily = Family.SOLID, elementOrder = {})
@TabInfo(tab = TAB_ABILITIES, iconName = "bolt", iconFamily = Family.SOLID, elementOrder = {})
@TabInfo(tab = TAB_TRAITS, iconName = "bolt", iconFamily = Family.SOLID, elementOrder = {})
@TabOrder({TAB_OVERVIEW, TAB_STATS, TAB_SKILLS,
        TAB_JOBS, TAB_ABILITIES, TAB_TRAITS})
@PluginInfo(name = "AuraSkills", iconName = "vial", iconFamily = Family.SOLID, color = Color.LIGHT_BLUE)
public class AuraSkillsDataExtension implements DataExtension {

    public static final String TAB_OVERVIEW = "Overview";
    public static final String TAB_STATS = "Stats";
    public static final String TAB_SKILLS = "Skills";
    public static final String TAB_JOBS = "Jobs";
    public static final String TAB_ABILITIES = "Abilities";
    public static final String TAB_TRAITS = "Traits";

    private final AuraSkillsApi auraSkills;

    public AuraSkillsDataExtension(AuraSkillsApi auraSkills) {
        this.auraSkills = auraSkills;
    }

    @DataBuilderProvider
    public ExtensionDataBuilder overview(UUID playerUUID) {
        SkillsUser skillsUser = auraSkills.getUser(playerUUID);
        List<String> jobs = new ArrayList<>();
        skillsUser.getJobs().forEach(job -> jobs.add(job.getId().toString()));

        ExtensionDataBuilder builder = newExtensionDataBuilder();
        return builder.addValue(Long.class, builder.valueBuilder("Job Limit")
                        .showOnTab(TAB_OVERVIEW)
                        .icon("brain", Family.SOLID, Color.BLUE)
                        .buildNumber(skillsUser.getJobLimit()))
                .addValue(String[].class, builder.valueBuilder("Jobs")
                        .showOnTab(TAB_OVERVIEW)
                        .icon("brain", Family.SOLID, Color.BLUE)
                        .buildGroup(jobs.toArray(new String[0])))
                .addValue(Double.class, builder.valueBuilder("Average Skill Level")
                        .showOnTab(TAB_SKILLS)
                        .buildDouble(skillsUser.getSkillAverage()))
                .addValue(Long.class, builder.valueBuilder("Power Level")
                        .showOnTab(TAB_SKILLS)
                        .buildNumber(skillsUser.getPowerLevel()))
                .addValue(String.class, builder.valueBuilder("Mana")
                        .showOnTab(TAB_OVERVIEW)
                        .icon("droplet", Family.SOLID, Color.GREEN)
                        .buildString(roundToDecimals(skillsUser.getMana(), 2) + " / "
                                + roundToDecimals(skillsUser.getMaxMana(), 2)))
                .addValue(String.class, builder.valueBuilder("Locale")
                        .showOnTab(TAB_OVERVIEW)
                        .icon("globe", Family.SOLID, Color.YELLOW)
                        .buildString(skillsUser.getLocale().getISO3Language()));
    }

    @TableProvider(tableColor = Color.BLUE)
    @Tab(TAB_SKILLS)
    public Table skills(UUID playerUUID) {
        Table.Factory skillsTable = Table.builder()
                .columnOne("Skill", new Icon(Family.SOLID, "brain", Color.BLUE))
                .columnTwo("Level", new Icon(Family.SOLID, "signal", Color.AMBER))
                .columnThree("Progress", new Icon(Family.SOLID, "percentage", Color.GREEN))
                .columnFour("XP to Next / Total XP Needed", new Icon(Family.SOLID, "bullseye", Color.YELLOW));

        SkillsUser skillsUser = auraSkills.getUser(playerUUID);
        for (Skill skill : Skills.values()) {
            String skillName = skill.getId().toString();
            int skillLevel = skillsUser.getSkillLevel(skill);
            double skillXp = skillsUser.getSkillXp(skill);

            int skillXpRequiredTotal = auraSkills.getXpRequirements().getXpRequired(skill, skillLevel + 1);
            double skillXpRequired = skillXpRequiredTotal - skillXp;
            double skillXpPercent = skillXp * 100 / skillXpRequiredTotal;

            String progress = roundToDecimals(skillXp, 2) + " (" + roundToDecimals(skillXpPercent, 2) + " %)";
            String xpRequired = roundToDecimals(skillXpRequired, 2) + " / "
                    + roundToDecimals(skillXpRequiredTotal, 2);
            skillsTable.addRow(skillName, skillLevel, progress, xpRequired);
        }
        return skillsTable.build();
    }

    @StatisticsProvider(iconName = "chart-bar", iconFamily = Family.SOLID, tableColor = Color.BLUE)
    @Tab(TAB_STATS)
    public Statistics stats(UUID playerUUID) {
        SkillsUser skillsUser = auraSkills.getUser(playerUUID);
        Statistics statistics = Statistics.create();
        for (Stat stat : Stats.values()) {
            String statId = stat.getId().toString();
            statistics.put(statId + ":level", Math.round(skillsUser.getStatLevel(stat)));
            statistics.put(statId + ":base", Math.round(skillsUser.getBaseStatLevel(stat)));
        }
        return statistics;
    }

    @FlagsProvider(text = "Ability Enabled", iconName = "toggle-on", iconFamily = Family.SOLID)
    public Flags groupAbilities(Group group) {
        String groupName = group.getGroupName();
        NamespacedId id = getId(groupName);
        Skill skill = auraSkills.getGlobalRegistry().getSkills().stream()
                .filter(s -> id.equals(s.getId()))
                .findFirst()
                .orElseThrow(NotReadyException::new);

        Flags flags = Flags.create();
        for (Ability ability : skill.getAbilities()) {
            try {
                flags.put(ability.getId().getSimpleName(), skill.isEnabled());
            } catch (Exception ignored) {
            }
        }
        for (ManaAbility manaAbility : ManaAbilities.values()) {
            try {
                flags.put(manaAbility.getId().getSimpleName(), skill.isEnabled());
            } catch (Exception ignored) {
            }
        }
        return flags;
    }

    @DataBuilderProvider
    public ExtensionDataBuilder groupOverview(Group group) {
        String groupName = group.getGroupName();
        NamespacedId id = getId(groupName);
        Skill skill = auraSkills.getGlobalRegistry().getSkills().stream()
                .filter(s -> id.equals(s.getId()))
                .findFirst()
                .orElseThrow(NotReadyException::new);

        ExtensionDataBuilder builder = newExtensionDataBuilder();
        return builder.addValue(Long.class, builder.valueBuilder("Max Skill Level")
                        .icon("signal", Family.SOLID, Color.BLUE)
                        .buildNumber(skill.getMaxLevel()))
                .addValue(Boolean.class, builder.valueBuilder("Enabled")
                        .icon("toggle-on", Family.SOLID, Color.BLUE)
                        .buildBoolean(skill.isEnabled()))
                .addValue(String.class, builder.valueBuilder("Description")
                        .icon("indent", Family.SOLID, Color.BLUE)
                        .buildString(skill.getDescription(Locale.ENGLISH)))
                .addValue(String.class, builder.valueBuilder("Display Name")
                        .icon("tag", Family.SOLID, Color.BLUE)
                        .buildString(skill.getDisplayName(Locale.ENGLISH)));
    }

    private static NamespacedId getId(String groupName) {
        try {
            return NamespacedId.fromString(groupName);
        } catch (IllegalArgumentException e) {
            throw new NotReadyException();
        }
    }

    @TableProvider(tableColor = Color.BLUE)
    @Tab(TAB_TRAITS)
    public Table traits(UUID playerUUID) {
        Table.Factory traitsTable = Table.builder()
                .columnOne("Trait", new Icon(Family.SOLID, "dna", Color.BLUE))
                .columnTwo("Bonus-Level", new Icon(Family.SOLID, "calculator", Color.AMBER))
                .columnThree("Effective-Level", new Icon(Family.SOLID, "cube", Color.GREEN));

        SkillsUser skillsUser = auraSkills.getUser(playerUUID);
        for (Trait trait : Traits.values()) {
            traitsTable.addRow(trait.getId().toString(),
                    roundToDecimals(skillsUser.getBonusTraitLevel(trait), 2),
                    roundToDecimals(skillsUser.getEffectiveTraitLevel(trait), 2));
        }
        return traitsTable.build();
    }

    @StatisticsProvider(iconName = "bolt", iconFamily = Family.SOLID, tableColor = Color.BLUE)
    @Tab(TAB_ABILITIES)
    public Statistics abilities(UUID playerUUID) {
        SkillsUser skillsUser = auraSkills.getUser(playerUUID);
        Statistics statistics = Statistics.create();
        for (Ability ability : Abilities.values()) {
            try {
                statistics.put("Ability:" + ability.getId(), (long) skillsUser.getAbilityLevel(ability));
            } catch (Exception ignored) {
            }
        }
        for (ManaAbility manaAbility : ManaAbilities.values()) {
            try {
                statistics.put("Mana ability:" + manaAbility.getId(),
                        (long) skillsUser.getManaAbilityLevel(manaAbility));
            } catch (Exception ignored) {
            }
        }
        return statistics;
    }

    private double roundToDecimals(double value, int decimals) {
        return Math.round(value * Math.pow(10, decimals)) / Math.pow(10, decimals);
    }
}
