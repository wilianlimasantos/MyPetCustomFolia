/*
 * This file is part of MyPet
 *
 * Copyright © 2011-2026 Keyle
 * MyPet is licensed under the GNU Lesser General Public License.
 *
 * MyPet is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * MyPet is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */

package de.Keyle.MyPet.api.util;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

public final class FoliaLib {

    private static final boolean IS_FOLIA;

    private static Object globalRegionScheduler;
    private static Object asyncScheduler;
    private static Method globalRun;
    private static Method globalRunDelayed;
    private static Method globalRunAtFixedRate;
    private static Method globalCancelTasks;
    private static Method asyncRunNow;
    private static Method asyncRunDelayed;
    private static Method asyncRunAtFixedRate;
    private static Method asyncCancelTasks;
    private static Method entityGetScheduler;
    private static Method entityRun;
    private static Method entityRunDelayed;
    private static final java.util.Map<Integer, Object> foliaTasks = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.atomic.AtomicInteger nextTaskId = new java.util.concurrent.atomic.AtomicInteger(
            0);

    static {
        boolean folia = false;
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            folia = true;
        } catch (ClassNotFoundException ignored) {
        }
        IS_FOLIA = folia;

        if (IS_FOLIA) {
            try {
                Method getGlobalRegionScheduler = Bukkit.getServer().getClass().getMethod("getGlobalRegionScheduler");
                globalRegionScheduler = getGlobalRegionScheduler.invoke(Bukkit.getServer());
                Class<?> globalSchedulerClass = globalRegionScheduler.getClass();

                globalRun = findMethod(globalSchedulerClass, "run", 2);
                globalRunDelayed = findMethod(globalSchedulerClass, "runDelayed", 3);
                globalRunAtFixedRate = findMethod(globalSchedulerClass, "runAtFixedRate", 4);
                globalCancelTasks = findMethod(globalSchedulerClass, "cancelTasks", 1);

                Method getAsyncScheduler = Bukkit.getServer().getClass().getMethod("getAsyncScheduler");
                asyncScheduler = getAsyncScheduler.invoke(Bukkit.getServer());
                Class<?> asyncSchedulerClass = asyncScheduler.getClass();

                asyncRunNow = findMethod(asyncSchedulerClass, "runNow", 2);
                asyncRunDelayed = findMethod(asyncSchedulerClass, "runDelayed", 4);
                asyncRunAtFixedRate = findMethod(asyncSchedulerClass, "runAtFixedRate", 5);
                asyncCancelTasks = findMethod(asyncSchedulerClass, "cancelTasks", 1);

                entityGetScheduler = Entity.class.getMethod("getScheduler");
                Class<?> entitySchedulerClass = Class
                        .forName("io.papermc.paper.threadedregions.scheduler.EntityScheduler");
                entityRun = findMethod(entitySchedulerClass, "run", 3);
                entityRunDelayed = findMethod(entitySchedulerClass, "runDelayed", 4);

            } catch (Exception e) {
                throw new RuntimeException("Failed to initialize Folia scheduler reflection", e);
            }
        }
    }

    private FoliaLib() {
    }

    public static boolean isFolia() {
        return IS_FOLIA;
    }

    public static void runSync(Plugin plugin, Runnable task) {
        if (IS_FOLIA) {
            try {
                globalRun.invoke(globalRegionScheduler, plugin, wrapConsumer(task));
            } catch (Exception e) {
                throw new RuntimeException("FoliaLib.runSync failed", e);
            }
        } else {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    public static void runLater(Plugin plugin, Runnable task, long delayTicks) {
        if (IS_FOLIA) {
            try {
                long delay = Math.max(1, delayTicks);
                globalRunDelayed.invoke(globalRegionScheduler, plugin, wrapConsumer(task), delay);
            } catch (Exception e) {
                throw new RuntimeException("FoliaLib.runLater failed", e);
            }
        } else {
            Bukkit.getScheduler().scheduleSyncDelayedTask(plugin, task, delayTicks);
        }
    }

    public static int runTimer(Plugin plugin, Runnable task, long delayTicks, long periodTicks) {
        if (IS_FOLIA) {
            try {
                long delay = Math.max(1, delayTicks);
                long period = Math.max(1, periodTicks);
                int id = nextTaskId.incrementAndGet();
                Object scheduledTask = globalRunAtFixedRate.invoke(globalRegionScheduler, plugin,
                        wrapConsumerForTimer(task, id), delay, period);
                foliaTasks.put(id, scheduledTask);
                return id;
            } catch (Exception e) {
                throw new RuntimeException("FoliaLib.runTimer failed", e);
            }
        } else {
            return Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, task, delayTicks, periodTicks);
        }
    }

    public static void runAsync(Plugin plugin, Runnable task) {
        if (IS_FOLIA) {
            try {
                asyncRunNow.invoke(asyncScheduler, plugin, wrapConsumer(task));
            } catch (Exception e) {
                throw new RuntimeException("FoliaLib.runAsync failed", e);
            }
        } else {
            Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
        }
    }

    public static void runLaterAsync(Plugin plugin, Runnable task, long delayTicks) {
        if (IS_FOLIA) {
            try {
                long delayMs = Math.max(1, delayTicks * 50);
                asyncRunDelayed.invoke(asyncScheduler, plugin, wrapConsumer(task), delayMs, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                throw new RuntimeException("FoliaLib.runLaterAsync failed", e);
            }
        } else {
            Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, task, delayTicks);
        }
    }

    public static int runTimerAsync(Plugin plugin, Runnable task, long delayTicks, long periodTicks) {
        if (IS_FOLIA) {
            try {
                long delayMs = Math.max(1, delayTicks * 50);
                long periodMs = Math.max(1, periodTicks * 50);
                int id = nextTaskId.incrementAndGet();
                Object scheduledTask = asyncRunAtFixedRate.invoke(asyncScheduler, plugin,
                        wrapConsumerForTimer(task, id), delayMs, periodMs,
                        TimeUnit.MILLISECONDS);
                foliaTasks.put(id, scheduledTask);
                return id;
            } catch (Exception e) {
                throw new RuntimeException("FoliaLib.runTimerAsync failed", e);
            }
        } else {
            return Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, task, delayTicks, periodTicks).getTaskId();
        }
    }

    public static void runAtEntity(Plugin plugin, Entity entity, Runnable task, Runnable retired) {
        if (IS_FOLIA) {
            try {
                Object entityScheduler = entityGetScheduler.invoke(entity);
                entityRun.invoke(entityScheduler, plugin, wrapConsumer(task), retired);
            } catch (Exception e) {
                throw new RuntimeException("FoliaLib.runAtEntity failed", e);
            }
        } else {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    public static void runAtEntityLater(Plugin plugin, Entity entity, Runnable task, Runnable retired, long delayTicks) {
        if (IS_FOLIA) {
            try {
                Object entityScheduler = entityGetScheduler.invoke(entity);
                long delay = Math.max(1, delayTicks);
                entityRunDelayed.invoke(entityScheduler, plugin, wrapConsumer(task), retired, delay);
            } catch (Exception e) {
                throw new RuntimeException("FoliaLib.runAtEntityLater failed", e);
            }
        } else {
            Bukkit.getScheduler().scheduleSyncDelayedTask(plugin, task, delayTicks);
        }
    }

    public static void cancelTask(int taskId) {
        if (IS_FOLIA) {
            Object task = foliaTasks.remove(taskId);
            if (task != null) {
                try {
                    task.getClass().getMethod("cancel").invoke(task);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to cancel Folia ScheduledTask", e);
                }
            }
        } else {
            Bukkit.getScheduler().cancelTask(taskId);
        }
    }

    public static void cancelAllTasks(Plugin plugin) {
        if (IS_FOLIA) {
            try {
                globalCancelTasks.invoke(globalRegionScheduler, plugin);
                asyncCancelTasks.invoke(asyncScheduler, plugin);
            } catch (Exception e) {
                throw new RuntimeException("FoliaLib.cancelAllTasks failed", e);
            }
        } else {
            Bukkit.getScheduler().cancelTasks(plugin);
        }
    }

    private static Method findMethod(Class<?> clazz, String name, int paramCount) {
        for (Method m : clazz.getMethods()) {
            if (m.getName().equals(name) && m.getParameterTypes().length == paramCount) {
                return m;
            }
        }
        for (Class<?> iface : clazz.getInterfaces()) {
            for (Method m : iface.getMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == paramCount) {
                    return m;
                }
            }
        }
        throw new RuntimeException(
                "Could not find method " + name + " with " + paramCount + " params in " + clazz.getName());
    }

    private static Object wrapConsumer(final Runnable task) {
        try {
            Class<?> consumerClass = Class.forName("java.util.function.Consumer");
            return java.lang.reflect.Proxy.newProxyInstance(
                    consumerClass.getClassLoader(),
                    new Class<?>[] { consumerClass },
                    new java.lang.reflect.InvocationHandler() {
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            if ("accept".equals(method.getName())) {
                                task.run();
                            }
                            return null;
                        }
                    });
        } catch (Exception e) {
            throw new RuntimeException("Failed to wrap Runnable as Consumer", e);
        }
    }

    private static Object wrapConsumerForTimer(final Runnable task, final int id) {
        try {
            Class<?> consumerClass = Class.forName("java.util.function.Consumer");
            return java.lang.reflect.Proxy.newProxyInstance(
                    consumerClass.getClassLoader(),
                    new Class<?>[] { consumerClass },
                    new java.lang.reflect.InvocationHandler() {
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            if ("accept".equals(method.getName())) {
                                Object scheduledTask = args[0];
                                try {
                                    Method isCancelledMethod = scheduledTask.getClass().getMethod("isCancelled");
                                    Object cancelled = isCancelledMethod.invoke(scheduledTask);
                                    if (Boolean.TRUE.equals(cancelled)) {
                                        foliaTasks.remove(id);
                                        return null;
                                    }
                                } catch (Exception ignored) {
                                }
                                task.run();
                            }
                            return null;
                        }
                    });
        } catch (Exception e) {
            throw new RuntimeException("Failed to wrap Runnable as Consumer for timer", e);
        }
    }
}
