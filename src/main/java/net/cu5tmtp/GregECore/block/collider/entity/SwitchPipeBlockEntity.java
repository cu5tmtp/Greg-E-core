package net.cu5tmtp.GregECore.block.collider.entity;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.widget.IntInputWidget;
import com.lowdragmc.lowdraglib.gui.modular.IUIHolder;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderCurve;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SwitchPipeBlockEntity extends BlockEntity implements IUIHolder.BlockEntityUI {

    private static final String SPEED_TAG = "Speed";
    private static final int DEFAULT_SPEED = 25;

    private int speed = DEFAULT_SPEED;

    public SwitchPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int value) {
        int clamped = Mth.clamp(value, 1, ColliderCurve.MAX_SPEED);
        if (clamped != speed) {
            speed = clamped;
            setChanged();
        }
    }

    @Override
    public ModularUI createUI(Player player) {
        ModularUI ui = new ModularUI(190, 62, this, player).background(GuiTextures.BACKGROUND);
        addLabel(ui, 7, "block.gregecore.collider_switch_pipe");
        addLabel(ui, 20, "gregecore.gui.collider_switch.speed");
        ui.widget(new IntInputWidget(7, 34, 176, 20, this::getSpeed, this::setSpeed)
                .setMin(1)
                .setMax(ColliderCurve.MAX_SPEED));
        return ui;
    }

    private static void addLabel(ModularUI ui, int y, String key) {
        LabelWidget label = new LabelWidget(7, y, key);
        label.setDropShadow(false);
        label.setTextColor(0x404040);
        ui.widget(label);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt(SPEED_TAG, speed);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        speed = tag.contains(SPEED_TAG) ? Mth.clamp(tag.getInt(SPEED_TAG), 1, ColliderCurve.MAX_SPEED) : DEFAULT_SPEED;
    }
}
