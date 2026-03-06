/*
 * This file is part of MyPet
 *
 * Copyright © 2011-2019 Keyle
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

import de.Keyle.MyPet.MyPetApi;
import de.Keyle.MyPet.api.entity.MyPet;
import de.Keyle.MyPet.api.player.MyPetPlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class Timer {
    private static List<Integer> timerIDs = new ArrayList<>();
    private static final List<Scheduler> tasksToSchedule = new ArrayList<>();

    private Timer() {
    }

    public static void stopTimer() {
        if (!timerIDs.isEmpty()) {
            for (int timerID : timerIDs) {
                FoliaLib.cancelTask(timerID);
            }
            timerIDs.clear();
        }
    }

    public static void startTimer() {
        stopTimer();

        timerIDs.add(FoliaLib.runTimer(MyPetApi.getPlugin(), () -> {
            for (MyPet myPet : MyPetApi.getMyPetManager().getAllActiveMyPets()) {
                if (FoliaLib.isFolia()) {
                    MyPetPlayer owner = myPet.getOwner();
                    if (owner != null && owner.isOnline()) {
                        Player ownerPlayer = owner.getPlayer();
                        if (ownerPlayer != null) {
                            FoliaLib.runAtEntity(MyPetApi.getPlugin(), ownerPlayer, myPet::schedule, null);
                        }
                    }
                } else {
                    myPet.schedule();
                }
            }
        }, 0L, 20L));
        timerIDs.add(FoliaLib.runTimer(MyPetApi.getPlugin(), () -> {
            for (Scheduler task : tasksToSchedule) {
                task.schedule();
            }
        }, 5L, 20L));
        timerIDs.add(FoliaLib.runTimer(MyPetApi.getPlugin(), () -> {
            for (MyPetPlayer player : MyPetApi.getPlayerManager().getMyPetPlayers()) {
                if (FoliaLib.isFolia()) {
                    if (player != null && player.isOnline()) {
                        Player ownerPlayer = player.getPlayer();
                        if (ownerPlayer != null) {
                            FoliaLib.runAtEntity(MyPetApi.getPlugin(), ownerPlayer, player::schedule, null);
                        }
                    }
                } else {
                    player.schedule();
                }
            }
        }, 10L, 20L));
    }

    public static void reset() {
        tasksToSchedule.clear();
        stopTimer();
    }

    public static void addTask(Scheduler task) {
        tasksToSchedule.add(task);
    }

    public static void removeTask(Scheduler task) {
        tasksToSchedule.remove(task);
    }
}