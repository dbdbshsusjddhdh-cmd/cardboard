package io.papermc.paper.threadedregions.scheduler;

import java.util.function.Consumer;

import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Entity scheduler for a single-threaded server: runs on the main thread through the global scheduler and
 * stops (calling "retired") once the entity is no longer valid.
 */
public final class FallbackEntityScheduler implements EntityScheduler {

    private final Entity entity;

    public FallbackEntityScheduler(final Entity entity) {
        this.entity = entity;
    }

    private Consumer<ScheduledTask> guard(final Consumer<ScheduledTask> task, final @Nullable Runnable retired) {
        return scheduled -> {
            if (!this.entity.isValid()) {
                scheduled.cancel();
                if (retired != null) retired.run();
                return;
            }
            task.accept(scheduled);
        };
    }

    @Override
    public boolean execute(@NotNull final Plugin plugin, @NotNull final Runnable run, @Nullable final Runnable retired, final long delay) {
        if (!this.entity.isValid()) return false;
        this.runDelayed(plugin, t -> run.run(), retired, Math.max(1L, delay));
        return true;
    }

    @Override
    public @Nullable ScheduledTask run(@NotNull final Plugin plugin, @NotNull final Consumer<ScheduledTask> task, @Nullable final Runnable retired) {
        if (!this.entity.isValid()) return null;
        return plugin.getServer().getGlobalRegionScheduler().run(plugin, this.guard(task, retired));
    }

    @Override
    public @Nullable ScheduledTask runDelayed(@NotNull final Plugin plugin, @NotNull final Consumer<ScheduledTask> task, @Nullable final Runnable retired, final long delayTicks) {
        if (!this.entity.isValid()) return null;
        return plugin.getServer().getGlobalRegionScheduler().runDelayed(plugin, this.guard(task, retired), Math.max(1L, delayTicks));
    }

    @Override
    public @Nullable ScheduledTask runAtFixedRate(@NotNull final Plugin plugin, @NotNull final Consumer<ScheduledTask> task, @Nullable final Runnable retired, final long initialDelayTicks, final long periodTicks) {
        if (!this.entity.isValid()) return null;
        return plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(plugin, this.guard(task, retired), Math.max(1L, initialDelayTicks), Math.max(1L, periodTicks));
    }
}
