package com.github.teamfossilsarcheology.fossil;

import com.google.gson.Gson;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Shared incubation block with a blockstate species so every placed egg keeps its own texture. */
public final class DinosaurEggBlock extends MachineBlock {
    public static final List<String> SPECIES = loadSpecies();
    public static final IntegerProperty SPECIES_ID = IntegerProperty.create("species", 0, SPECIES.size() - 1);

    public DinosaurEggBlock(Properties properties) {
        super(properties);
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(ACTIVE, FACING, SPECIES_ID);
    }

    public static int indexOf(String species) {
        int index = SPECIES.indexOf(species);
        return index < 0 ? 0 : index;
    }

    public static BlockState withSpecies(BlockState state, String species) {
        return state.setValue(SPECIES_ID, indexOf(species));
    }

    private static List<String> loadSpecies() {
        try (var reader = new InputStreamReader(Objects.requireNonNull(DinosaurEggBlock.class.getResourceAsStream("/assets/fossil/items.json")), StandardCharsets.UTF_8)) {
            String[] names = new Gson().fromJson(reader, String[].class);
            List<String> species = new ArrayList<>();
            species.add("dodo");
            for (String name : names) {
                if (!name.startsWith("egg_item_")) continue;
                String value = name.substring("egg_item_".length());
                if (!value.equals("dodo")) species.add(value);
            }
            return List.copyOf(species);
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot load egg species catalog", exception);
        }
    }
}
