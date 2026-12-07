package gg.moonflower.etched.core.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes {@code StructureTemplatePool#templates} so village piece injection can append to it.
 *
 * <p>Two details matter here and both crashed the game once:</p>
 * <ul>
 *     <li>the field is declared as {@code ObjectArrayList<StructurePoolElement>}, so the accessor
 *     return type has to use that exact descriptor (declaring {@code List} makes Mixin throw
 *     {@code InvalidAccessorException} while the class loads);</li>
 *     <li>{@code StructureTemplatePool} already has a public {@code getTemplates()} method with a
 *     different return type, so the accessor is renamed with the {@code etched$} prefix.</li>
 * </ul>
 */
@Mixin(StructureTemplatePool.class)
public interface StructureTemplatePoolAccessor {

    @Accessor("templates")
    ObjectArrayList<StructurePoolElement> etched$getTemplates();
}
