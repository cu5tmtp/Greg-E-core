package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.gui;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.api.gui.widget.IntInputWidget;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.util.ClickData;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.cu5tmtp.GregECore.block.collider.ColliderPipeType;
import net.cu5tmtp.GregECore.client.collider.TrackPreview;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.ColliderLauncher;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.collider.TrackBuilder;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderCurve;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderTrack;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder.RingSettings;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder.TrackPlan;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder.TrackSettings;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder.TrackSurvey;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.MarkedPage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class TrackBuilderPage implements IFancyUIProvider {

    private static final int WIDTH = 338;
    private static final int HEIGHT = 190;
    private static final int COLUMN = 66;
    private static final int ROW = 23;
    private static final int ROWS_Y = 17;
    private static final int BUTTONS_Y = 111;
    private static final int ITEMS_Y = 131;
    private static final int TEXT_Y = 151;
    private static final int SURVEY_INTERVAL = 10;
    private static final String KEY = "gregecore.gui.track_builder.";
    private static final String STATUS = "gregecore.collider.builder.";

    private final ColliderLauncher machine;
    @Nullable
    private TrackSurvey survey;
    private TrackPlan surveyedPlan;
    private long surveyedAt;

    public TrackBuilderPage(ColliderLauncher machine) {
        this.machine = machine;
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        WidgetGroup group = new MarkedPage("track_builder", WIDTH, HEIGHT);
        String[] columns = {"diameter", "accelerators", "targets", "leave", "limits"};
        for (int column = 0; column < columns.length; column++) {
            group.addWidget(new LabelWidget(columnX(column), 5, KEY + columns[column]));
        }
        for (int row = 0; row < TrackSettings.MAX_RINGS; row++) {
            addRow(group, row);
        }
        addButton(group, 0, () -> KEY + "add", "add", clickData -> {
            if (!clickData.isRemote) {
                machine.addRing();
            }
        });
        addButton(group, 1, () -> KEY + "remove", "remove", clickData -> machine.changeTrackSettings(TrackSettings::withoutLastRing));
        addButton(group, 2, () -> KEY + (TrackPreview.isShown(machine.getPos()) ? "preview_off" : "preview"), "preview", clickData -> {
            if (clickData.isRemote) {
                TrackPreview.toggle(machine.getPos());
            }
        });
        addJobButton(group, 3, "build", TrackBuilder.Job.BUILD, machine.getBuilder()::build);
        addJobButton(group, 4, "take_apart", TrackBuilder.Job.TAKE_APART, machine.getBuilder()::takeApart);
        for (ColliderPipeType type : ColliderPipeType.values()) {
            addItem(group, type);
        }
        group.addWidget(new DraggableScrollableWidgetGroup(4, TEXT_Y, WIDTH - 8, HEIGHT - TEXT_Y - 4)
                .setBackground(machine.getScreenTexture())
                .addWidget(createText(4, 4, WIDTH - 18, this::addStatus)));
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        return group;
    }

    private static int columnX(int column) {
        return 14 + column * COLUMN;
    }

    private void addRow(WidgetGroup group, int row) {
        group.addWidget(new WidgetGroup(0, ROWS_Y + row * ROW, WIDTH, 20) {
            @Override
            public boolean isVisible() {
                return row < machine.getTrackSettings().rings().size();
            }

            @Override
            public boolean isActive() {
                return isVisible();
            }
        }
                .addWidget(new LabelWidget(5, 6, () -> String.valueOf(row + 1)))
                .addWidget(createInput(row, 0, "diameter", 1, RingSettings.MAX_DIAMETER, RingSettings::diameter, RingSettings::withDiameter))
                .addWidget(createInput(row, 1, "accelerators", 1, RingSettings.MAX_ACCELERATORS, RingSettings::accelerators, RingSettings::withAccelerators))
                .addWidget(createInput(row, 2, "targets", 0, RingSettings.MAX_TARGETS, RingSettings::targets, RingSettings::withTargets))
                .addWidget(createInput(row, 3, "leave", 1, ColliderCurve.MAX_SPEED, RingSettings::leaveSpeed, RingSettings::withLeaveSpeed))
                .addWidget(createText(columnX(4), 0, 0, text -> addLimits(text, row))));
    }

    private Widget createInput(int row, int column, String name, int min, int max, ToIntFunction<RingSettings> getter,
                               BiFunction<RingSettings, Integer, RingSettings> setter) {
        boolean leave = name.equals("leave");
        Supplier<Integer> value = () -> {
            List<RingSettings> rings = machine.getTrackSettings().rings();
            return row < rings.size() ? getter.applyAsInt(rings.get(row)) : min;
        };
        Consumer<Integer> change = changed -> machine.changeTrackSettings(settings -> row < settings.rings().size() ?
                settings.with(row, setter.apply(settings.rings().get(row), changed)) : settings);
        return new IntInputWidget(columnX(column), 0, COLUMN - 4, 20, value, change) {
            @Override
            public boolean isVisible() {
                return !leave || row + 1 < machine.getTrackSettings().rings().size();
            }

            @Override
            public boolean isActive() {
                return isVisible();
            }
        }.setMin(min).setMax(max).setHoverTooltips(KEY + name + ".tooltip");
    }

    private void addButton(WidgetGroup group, int column, Supplier<String> text, String name, Consumer<ClickData> onPressed) {
        int width = (WIDTH - 8) / 5;
        group.addWidget(new ButtonWidget(4 + column * width, BUTTONS_Y, width - 2, 16,
                new GuiTextureGroup(GuiTextures.VANILLA_BUTTON, new TextTexture(text)), onPressed)
                .setHoverTooltips(KEY + name + ".tooltip"));
    }

    private void addJobButton(WidgetGroup group, int column, String name, TrackBuilder.Job job, Consumer<ServerPlayer> start) {
        addButton(group, column, () -> KEY + (machine.getBuilderJob() == job ? "stop" : name), name, clickData -> {
            if (!clickData.isRemote && group.getGui().entityPlayer instanceof ServerPlayer player) {
                if (machine.getBuilderJob() == TrackBuilder.Job.NONE) {
                    start.accept(player);
                } else if (machine.getBuilderJob() == job) {
                    machine.getBuilder().stop();
                }
                survey = null;
            }
        });
    }

    private void addItem(WidgetGroup group, ColliderPipeType type) {
        ItemStack stack = new ItemStack(TrackBuilder.getItem(type));
        int x = 4 + type.ordinal() * ((WIDTH - 8) / 5);
        group.addWidget(new ImageWidget(x, ITEMS_Y, 16, 16, new ItemStackTexture(stack))
                .setHoverTooltips(stack.getHoverName(), Component.translatable(KEY + "needed")));
        group.addWidget(createText(x + 18, ITEMS_Y + 4, 0, text -> {
            if (group.getGui() != null) {
                int needed = getSurvey().needed().getOrDefault(type, 0);
                int owned = countItems(group.getGui().entityPlayer, stack);
                text.add(Component.literal(needed + " / " + owned).withStyle(
                        needed == 0 ? ChatFormatting.GRAY : owned >= needed ? ChatFormatting.GREEN : ChatFormatting.RED));
            }
        }));
    }

    private static int countItems(Player player, ItemStack stack) {
        return player.getInventory().countItem(stack.getItem());
    }

    private ComponentPanelWidget createText(int x, int y, int width, Consumer<List<Component>> text) {
        return machine.isRemote() ? new ComponentPanelWidget(x, y, List.of()).setMaxWidthLimit(width) :
                new ComponentPanelWidget(x, y, text).setMaxWidthLimit(width);
    }

    private TrackSurvey getSurvey() {
        Level level = machine.getLevel();
        TrackPlan plan = machine.getPlan();
        long time = level.getGameTime();
        if (survey == null || plan != surveyedPlan || Math.abs(time - surveyedAt) >= SURVEY_INTERVAL) {
            survey = TrackSurvey.of(level, plan);
            surveyedPlan = plan;
            surveyedAt = time;
        }
        return survey;
    }

    private void addLimits(List<Component> text, int row) {
        TrackPlan.Limits limits = machine.getPlan().getLimits();
        if (row < limits.rings().size()) {
            text.add(Component.translatable(KEY + "limit_ring", limits.rings().get(row)).withStyle(ChatFormatting.AQUA));
        }
        if (row < limits.exits().size()) {
            text.add(Component.translatable(KEY + "limit_exit", limits.exits().get(row)).withStyle(ChatFormatting.GOLD));
        }
    }

    private void addStatus(List<Component> text) {
        TrackPlan plan = machine.getPlan();
        if (!machine.isFormed()) {
            text.add(Component.translatable(STATUS + "not_formed").withStyle(ChatFormatting.RED));
            return;
        }
        TrackBuilder builder = machine.getBuilder();
        if (machine.getBuilderJob() != TrackBuilder.Job.NONE) {
            text.add(Component.translatable(STATUS + machine.getBuilderJob().name().toLowerCase(Locale.ROOT),
                    builder.getDone(), builder.getTotal()).withStyle(ChatFormatting.AQUA));
            return;
        }
        if (builder.getResult() == TrackBuilder.Result.IN_FLIGHT) {
            text.add(Component.translatable(builder.getResult().getKey()).withStyle(ChatFormatting.RED));
        }
        TrackPlan.Failure failure = plan.getFailure();
        if (failure != null) {
            text.add(describe(failure).withStyle(ChatFormatting.RED));
            return;
        }
        TrackSurvey site = getSurvey();
        ColliderTrack standing = machine.getTrack();
        boolean otherTrack = standing != null && standing.isValid() && !site.isComplete() &&
                builder.getResult() != TrackBuilder.Result.NOT_LOADED && builder.getResult() != TrackBuilder.Result.NOT_ALLOWED;
        if (otherTrack) {
            text.add(Component.translatable(STATUS + "other_track", standing.getPipes().size()).withStyle(ChatFormatting.GREEN));
            text.add(Component.translatable(STATUS + "other_settings").withStyle(ChatFormatting.YELLOW));
        } else {
            text.add(getSiteStatus(builder, site));
        }
        text.add(Component.translatable(STATUS + "size", plan.getWidth(), plan.getWidth(), plan.getPipes().size())
                .withStyle(ChatFormatting.GRAY));
        if (!otherTrack && !site.different().isEmpty() && !site.missing().isEmpty()) {
            text.add(describeDifferent(site));
        }
    }

    private static Component describeDifferent(TrackSurvey site) {
        return Component.translatable(STATUS + "different", site.different().size()).withStyle(ChatFormatting.YELLOW);
    }

    private static MutableComponent describe(TrackPlan.Failure failure) {
        String key = STATUS + "problem." + failure.problem().name().toLowerCase(Locale.ROOT);
        boolean hopeless = failure.problem() == TrackPlan.Problem.RING_TOO_SMALL && failure.value() == 0;
        return Component.translatable(hopeless ? key + ".hopeless" : key, failure.ring(), failure.value());
    }

    private Component getSiteStatus(TrackBuilder builder, TrackSurvey site) {
        if (builder.getResult() == TrackBuilder.Result.NOT_LOADED) {
            return Component.translatable(builder.getResult().getKey()).withStyle(ChatFormatting.YELLOW);
        }
        if (!site.unloaded().isEmpty()) {
            return at("unloaded", site.unloaded()).withStyle(ChatFormatting.RED);
        }
        if (!site.blocked().isEmpty()) {
            return at("blocked", site.blocked()).withStyle(ChatFormatting.RED);
        }
        if (site.conflict() != null) {
            BlockPos pos = site.conflict();
            return Component.translatable(STATUS + "conflict", pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.RED);
        }
        if (builder.getResult() == TrackBuilder.Result.NOT_ALLOWED) {
            return Component.translatable(builder.getResult().getKey()).withStyle(ChatFormatting.RED);
        }
        if (site.missing().isEmpty() && !site.different().isEmpty()) {
            return describeDifferent(site);
        }
        if (site.isComplete()) {
            return Component.translatable(STATUS + "complete").withStyle(ChatFormatting.GREEN);
        }
        if (builder.getResult() == TrackBuilder.Result.PIPES_MISSING) {
            return Component.translatable(builder.getResult().getKey(), site.missing().size()).withStyle(ChatFormatting.YELLOW);
        }
        return Component.translatable(STATUS + "ready", site.missing().size()).withStyle(ChatFormatting.WHITE);
    }

    private static MutableComponent at(String name, Set<BlockPos> positions) {
        BlockPos pos = positions.iterator().next();
        return Component.translatable(STATUS + name, positions.size(), pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public boolean hasPlayerInventory() {
        return false;
    }

    @Override
    public void attachConfigurators(ConfiguratorPanel configuratorPanel) {
        machine.attachConfigurators(configuratorPanel);
    }

    @Override
    public IGuiTexture getTabIcon() {
        return new ItemStackTexture(new ItemStack(TrackBuilder.getItem(ColliderPipeType.SWITCH)));
    }

    @Override
    public Component getTitle() {
        return Component.translatable(KEY + "title");
    }

    @Override
    public List<Component> getTabTooltips() {
        return List.of(getTitle());
    }
}
