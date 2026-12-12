package net.cu5tmtp.GregECore.integration.jade.provider;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.structure.StructureErrorText;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.List;

@SuppressWarnings("removal")
public class StructureDetailsProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final ResourceLocation UID = new ResourceLocation("gregecore", "structure_details");
    private static final String KEY = "GregEStructureDetails";

    @Override
    public int getDefaultPriority() {
        return 10;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(KEY)) return;
        ListTag lines = data.getList(KEY, Tag.TAG_STRING);
        for (int i = 0; i < lines.size(); i++) {
            Component line = Component.Serializer.fromJson(lines.getString(i));
            if (line != null) tooltip.add(line);
        }
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof MetaMachineBlockEntity be &&
                be.getMetaMachine() instanceof IMultiController controller) {
            List<Component> details = StructureErrorText.getDetails(controller);
            if (details.isEmpty()) return;
            ListTag lines = new ListTag();
            for (Component line : details) {
                lines.add(StringTag.valueOf(Component.Serializer.toJson(line)));
            }
            data.put(KEY, lines);
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
