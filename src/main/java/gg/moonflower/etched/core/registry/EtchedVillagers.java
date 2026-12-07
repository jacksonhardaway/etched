package gg.moonflower.etched.core.registry;

import com.google.common.collect.ImmutableSet;
import gg.moonflower.etched.core.Etched;
import gg.moonflower.etched.core.mixin.StructureTemplatePoolAccessor;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.ProcessorLists;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class EtchedVillagers {

    public static final ResourceKey<PoiType> BARD_POI_KEY = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Etched.etchedPath("bard"));

    public static final RegistryEntry<PoiType> BARD_POI = RegistryEntry.register(BuiltInRegistries.POINT_OF_INTEREST_TYPE, "bard",
            () -> new PoiType(ImmutableSet.<net.minecraft.world.level.block.state.BlockState>builder().addAll(Blocks.NOTE_BLOCK.getStateDefinition().getPossibleStates()).build(), 1, 1));

    public static final RegistryEntry<VillagerProfession> BARD = RegistryEntry.register(BuiltInRegistries.VILLAGER_PROFESSION, "bard",
            () -> new VillagerProfession(Component.translatable("entity.etched.villager.bard"),
                    poi -> poi.is(BARD_POI_KEY),
                    poi -> poi.is(BARD_POI_KEY),
                    ImmutableSet.of(), ImmutableSet.of(), null, new Int2ObjectOpenHashMap<>()));

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            RegistryAccess.Frozen access = server.registryAccess();
            Optional<Registry<StructureTemplatePool>> templateRegistryOptional = access.lookup(Registries.TEMPLATE_POOL);
            Optional<Registry<StructureProcessorList>> processorListRegistryOptional = access.lookup(Registries.PROCESSOR_LIST);
            if (templateRegistryOptional.isEmpty() || processorListRegistryOptional.isEmpty()) {
                return;
            }

            Registry<StructureTemplatePool> templatePools = templateRegistryOptional.get();
            Registry<StructureProcessorList> processorLists = processorListRegistryOptional.get();
            createVillagePiece(templatePools, processorLists, "plains", "bard_house", 1, 2, ProcessorLists.MOSSIFY_10_PERCENT, ProcessorLists.ZOMBIE_PLAINS);
            createVillagePiece(templatePools, processorLists, "desert", "bard_house", 1, 2, ProcessorLists.ZOMBIE_DESERT);
            createVillagePiece(templatePools, processorLists, "savanna", "bard_house", 1, 4, ProcessorLists.ZOMBIE_SAVANNA);
            createVillagePiece(templatePools, processorLists, "snowy", "bard_house", 1, 4, ProcessorLists.ZOMBIE_SNOWY);
            createVillagePiece(templatePools, processorLists, "taiga", "bard_house", 1, 4, ProcessorLists.MOSSIFY_10_PERCENT, ProcessorLists.ZOMBIE_TAIGA);
        });
    }

    private static void createVillagePiece(Registry<StructureTemplatePool> templatePools, Registry<StructureProcessorList> processorLists, String village, String name, int houseId, int weight, ResourceKey<StructureProcessorList> zombieProcessor) {
        createVillagePiece(templatePools, processorLists, village, name, houseId, weight, ResourceKey.create(Registries.PROCESSOR_LIST, Identifier.withDefaultNamespace(name)), zombieProcessor);
    }

    private static void createVillagePiece(Registry<StructureTemplatePool> templatePools, Registry<StructureProcessorList> processorLists, String village, String name, int houseId, int weight, ResourceKey<StructureProcessorList> normalProcessor, ResourceKey<StructureProcessorList> zombieProcessor) {
        Identifier structure = Etched.etchedPath("village/" + village + "/houses/" + village + "_" + name + "_" + houseId);
        addToPool(templatePools.get(Identifier.withDefaultNamespace("village/" + village + "/houses")).orElse(null), structure, processorLists.get(normalProcessor).orElse(null), weight);
        addToPool(templatePools.get(Identifier.withDefaultNamespace("village/" + village + "/zombie/houses")).orElse(null), structure, processorLists.get(zombieProcessor).orElse(null), weight);
    }

    private static void addToPool(@Nullable Holder<StructureTemplatePool> pool, Identifier pieceId, @Nullable Holder<StructureProcessorList> processorList, int weight) {
        if (pool == null || processorList == null) {
            return;
        }

        StructurePoolElement piece = StructurePoolElement.legacy(pieceId.toString(), processorList).apply(StructureTemplatePool.Projection.RIGID);
        List<StructurePoolElement> templates = ((StructureTemplatePoolAccessor) pool.value()).etched$getTemplates();
        if (templates == null) {
            return;
        }

        for (int i = 0; i < weight; i++) {
            templates.add(piece);
        }
    }
}
