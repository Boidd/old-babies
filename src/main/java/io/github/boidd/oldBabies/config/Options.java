package io.github.boidd.oldBabies.config;

import java.util.List;

public class Options {

    public static final String SHRINK_HELD_ITEMS = "shrink_held_items";
    public static final String FIX_ELYTRAS = "fix_elytras";
    public static final String HIDE_BUTTON = "hide_button";

    public static final String USE_OLD_ADULT_RABBITS = "use_old_adult_rabbits";
    public static final String USE_OLD_BABY_RABBITS = "use_old_baby_rabbits";
    public static final String SHRINK_RABBITS = "shrink_rabbits";
    public static final String RABBIT_RESOURCE_PACK_COMPATIBILITY = "rabbit_resource_pack_compatibility";

    private static final List<DescribedOption> describedOptions = List.of(
        new DescribedOption(SHRINK_HELD_ITEMS, "Shrink held items", "Shrinks the items held by old baby mobs. Turning this off will mean that held items displayed by old babies will appear like they do with new baby mobs.", true),
        new DescribedOption(FIX_ELYTRAS, "Fix baby elytras", "Correctly aligns elytras to the back of baby mobs for both new and old babies", true),
        new DescribedOption(HIDE_BUTTON, "Hide config button", "Hides the old babies config button from the resource packs screen", false),

        new DescribedOption(USE_OLD_ADULT_RABBITS, "Use the old adult rabbit model", "Uses the old rabbit model for adult rabbits", false),
        new DescribedOption(USE_OLD_BABY_RABBITS, "Use the old baby rabbit model", "Uses the old rabbit model for baby rabbits", false),
        new DescribedOption(SHRINK_RABBITS, "Shrink adult rabbits", "Shrinks the visual size of adult rabbits to their size between 1.9 and 1.21.11", false),
        new DescribedOption(RABBIT_RESOURCE_PACK_COMPATIBILITY, "Rabbit resource pack compatibility", "Uses the standard texture location for the texture of old rabbits. This will make their appearance glitched if you are not using a resource pack with rabbit textures in the correct old format!", false)
    );

    private record DescribedOption(String optionKey, String displayName, String description, boolean defaultValue) {}

    private static DescribedOption getOption(String optionKey) {
        for (DescribedOption option : describedOptions) {
            if (option.optionKey().equals(optionKey)) return option;
        }
        return null;
    }

    public static String getOptionDisplayName(String optionKey) {
        DescribedOption option = getOption(optionKey);
        if (option != null) return option.displayName();
        return optionKey;
    }

    public static String getOptionDescription(String optionKey) {
        DescribedOption option = getOption(optionKey);
        if (option != null) return option.description();
        return "";
    }

    public static void loadDefaultOptions(Config config) {
        for (DescribedOption option : describedOptions) {
            String optionKey = option.optionKey();
            boolean defaultValue = option.defaultValue();
            config.setOptionValue(optionKey, defaultValue);
        }
    }

}
